using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using NhaTroApi.Data;
using NhaTroApi.Dtos;
using NhaTroApi.Entities;

namespace NhaTroApi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class BookingsController : ControllerBase
    {
        private readonly NhaTroDbContext _context;

        public BookingsController(NhaTroDbContext context)
        {
            _context = context;
        }

        // GET: api/bookings
        [HttpGet]
        public async Task<ActionResult<IEnumerable<object>>> GetBookings([FromQuery] int? userId)
        {
            var query = _context.Bookings
                .Include(b => b.User)
                .Include(b => b.Room)
                .Include(b => b.Payment)
                .AsQueryable();

            if (userId.HasValue)
            {
                query = query.Where(b => b.UserId == userId.Value);
            }

            var result = await query.Select(b => new
            {
                b.Id,
                b.UserId,
                UserName = b.User != null ? b.User.FullName : "",
                UserPhone = b.User != null ? b.User.Phone : "",
                b.RoomId,
                RoomCode = b.Room != null ? b.Room.RoomCode : "",
                RoomName = b.Room != null ? b.Room.RoomName : "",
                ImageUrl = b.Room != null ? b.Room.ImageUrl : "",
                Price = b.Room != null ? b.Room.Price : 0,
                b.DepositAmount,
                b.BookingDate,
                b.Status,
                PaymentStatus = b.Payment != null ? b.Payment.Status : "PENDING"
            }).ToListAsync();

            return Ok(result);
        }

        // GET: api/bookings/5
        [HttpGet("{id}")]
        public async Task<ActionResult<object>> GetBooking(int id)
        {
            var b = await _context.Bookings
                .Include(b => b.User)
                .Include(b => b.Room)
                .Include(b => b.Payment)
                .FirstOrDefaultAsync(x => x.Id == id);

            if (b == null) return NotFound(new { message = "Không tìm thấy đơn đặt phòng" });

            return Ok(new
            {
                b.Id,
                b.UserId,
                UserName = b.User != null ? b.User.FullName : "",
                UserPhone = b.User != null ? b.User.Phone : "",
                b.RoomId,
                RoomCode = b.Room != null ? b.Room.RoomCode : "",
                RoomName = b.Room != null ? b.Room.RoomName : "",
                ImageUrl = b.Room != null ? b.Room.ImageUrl : "",
                Price = b.Room != null ? b.Room.Price : 0,
                b.DepositAmount,
                b.BookingDate,
                b.Status,
                PaymentStatus = b.Payment != null ? b.Payment.Status : "PENDING"
            });
        }

        // POST: api/bookings (Tạo Booking với Status = PENDING_PAYMENT trước khi thanh toán)
        [HttpPost]
        public async Task<ActionResult<object>> CreateBooking([FromBody] CreateBookingDto model)
        {
            var room = await _context.Rooms.FindAsync(model.RoomId);
            if (room == null) return NotFound(new { message = "Không tìm thấy phòng trọ" });

            if (room.Status != "AVAILABLE")
            {
                return BadRequest(new { message = "Phòng trọ này hiện đã được đặt!" });
            }

            decimal depositAmount = Math.Round(room.Price * 0.3m, 0); // Tiền cọc 30%

            var booking = new Booking
            {
                UserId = model.UserId,
                RoomId = model.RoomId,
                BookingDate = DateTime.Now,
                DepositAmount = depositAmount,
                Status = "PENDING_PAYMENT"
            };

            _context.Bookings.Add(booking);
            await _context.SaveChangesAsync();

            return Ok(new
            {
                booking.Id,
                booking.UserId,
                booking.RoomId,
                RoomCode = room.RoomCode,
                RoomName = room.RoomName,
                ImageUrl = room.ImageUrl,
                Price = room.Price,
                DepositAmount = depositAmount,
                booking.BookingDate,
                booking.Status
            });
        }

        // PUT: api/bookings/cancel
        [HttpPut("cancel")]
        public async Task<IActionResult> CancelBooking([FromBody] CancelBookingDto model)
        {
            var booking = await _context.Bookings
                .Include(b => b.Room)
                .FirstOrDefaultAsync(b => b.Id == model.BookingId);

            if (booking == null) return NotFound(new { message = "Không tìm thấy đơn đặt phòng" });

            booking.Status = "CANCELLED";
            if (booking.Room != null)
            {
                booking.Room.Status = "AVAILABLE";
            }

            await _context.SaveChangesAsync();
            return Ok(new { message = "Đã hủy đơn đặt phòng thành công!" });
        }
    }
}
