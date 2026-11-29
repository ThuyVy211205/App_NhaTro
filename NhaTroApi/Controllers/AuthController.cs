using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using NhaTroApi.Data;
using NhaTroApi.Dtos;
using NhaTroApi.Entities;
using System.Security.Cryptography;
using System.Text;

namespace NhaTroApi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class AuthController : ControllerBase
    {
        private readonly NhaTroDbContext _context;

        public AuthController(NhaTroDbContext context)
        {
            _context = context;
        }

        [HttpPost("register")]
        public async Task<ActionResult<AuthResponseDto>> Register([FromBody] RegisterDto model)
        {
            if (string.IsNullOrWhiteSpace(model.Email) || string.IsNullOrWhiteSpace(model.Password))
            {
                return BadRequest(new { message = "Email và Mật khẩu không được để trống!" });
            }

            if (await _context.Users.AnyAsync(u => u.Email.ToLower() == model.Email.ToLower()))
            {
                return BadRequest(new { message = "Email này đã được sử dụng!" });
            }

            if (!string.IsNullOrWhiteSpace(model.Phone) && await _context.Users.AnyAsync(u => u.Phone == model.Phone))
            {
                return BadRequest(new { message = "Số điện thoại này đã được sử dụng!" });
            }

            var user = new User
            {
                FullName = model.FullName,
                Phone = model.Phone,
                Email = model.Email.Trim(),
                PasswordHash = HashPassword(model.Password.Trim()),
                Role = "CUSTOMER",
                AvatarUrl = model.AvatarUrl,
                CreatedDate = DateTime.Now
            };

            _context.Users.Add(user);
            await _context.SaveChangesAsync();

            return Ok(new AuthResponseDto
            {
                Id = user.Id,
                FullName = user.FullName,
                Phone = user.Phone,
                Email = user.Email,
                Role = user.Role,
                AvatarUrl = user.AvatarUrl,
                Token = "JWT_TOKEN_" + user.Id + "_" + Guid.NewGuid().ToString("N")
            });
        }

        [HttpPost("login")]
        public async Task<ActionResult<AuthResponseDto>> Login([FromBody] LoginDto model)
        {
            if (string.IsNullOrWhiteSpace(model.Email) || string.IsNullOrWhiteSpace(model.Password))
            {
                return Unauthorized(new { message = "Email hoặc mật khẩu không chính xác!" });
            }

            var trimmedEmail = model.Email.Trim().ToLower();
            var inputPassword = model.Password.Trim();

            var user = await _context.Users.FirstOrDefaultAsync(u => u.Email.ToLower() == trimmedEmail);
            if (user == null)
            {
                return Unauthorized(new { message = "Email hoặc mật khẩu không chính xác!" });
            }

            bool isPasswordMatch = string.Equals(user.PasswordHash, inputPassword, StringComparison.Ordinal)
                || string.Equals(user.PasswordHash, HashPassword(inputPassword), StringComparison.Ordinal);

            if (!isPasswordMatch)
            {
                return Unauthorized(new { message = "Email hoặc mật khẩu không chính xác!" });
            }

            return Ok(new AuthResponseDto
            {
                Id = user.Id,
                FullName = user.FullName,
                Phone = user.Phone,
                Email = user.Email,
                Role = user.Role,
                AvatarUrl = user.AvatarUrl,
                Token = "JWT_TOKEN_" + user.Id + "_" + Guid.NewGuid().ToString("N")
            });
        }

        [HttpPut("profile")]
        public async Task<ActionResult<AuthResponseDto>> UpdateProfile([FromBody] UpdateProfileDto model)
        {
            int searchId = model.Id > 0 ? model.Id : model.UserId;
            var user = await _context.Users.FindAsync(searchId);
            if (user == null) return NotFound(new { message = "Không tìm thấy tài khoản người dùng" });

            if (!string.IsNullOrWhiteSpace(model.FullName)) user.FullName = model.FullName;
            if (!string.IsNullOrWhiteSpace(model.Phone)) user.Phone = model.Phone;
            if (!string.IsNullOrWhiteSpace(model.Email)) user.Email = model.Email;
            if (!string.IsNullOrWhiteSpace(model.AvatarUrl)) user.AvatarUrl = model.AvatarUrl;

            await _context.SaveChangesAsync();

            return Ok(new AuthResponseDto
            {
                Id = user.Id,
                FullName = user.FullName,
                Phone = user.Phone,
                Email = user.Email,
                Role = user.Role,
                AvatarUrl = user.AvatarUrl,
                Token = "JWT_TOKEN_" + user.Id
            });
        }

        public static string HashPassword(string password)
        {
            using var sha256 = SHA256.Create();
            var bytes = sha256.ComputeHash(Encoding.UTF8.GetBytes(password));
            var builder = new StringBuilder();
            foreach (var b in bytes)
            {
                builder.Append(b.ToString("x2"));
            }
            return builder.ToString();
        }
    }
}
