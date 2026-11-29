using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using NhaTroApi.Data;
using NhaTroApi.Entities;

namespace NhaTroApi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class RoomsController : ControllerBase
    {
        private readonly NhaTroDbContext _context;

        public RoomsController(NhaTroDbContext context)
        {
            _context = context;
        }

        // GET: api/rooms
        [HttpGet]
        public async Task<ActionResult<IEnumerable<Room>>> GetRooms([FromQuery] string? status)
        {
            var query = _context.Rooms.AsQueryable();
            if (!string.IsNullOrEmpty(status))
            {
                query = query.Where(r => r.Status == status);
            }
            return await query.ToListAsync();
        }

        // GET: api/rooms/5
        [HttpGet("{id}")]
        public async Task<ActionResult<Room>> GetRoom(int id)
        {
            var room = await _context.Rooms.FindAsync(id);
            if (room == null) return NotFound(new { message = "Không tìm thấy phòng" });
            return Ok(room);
        }

        // POST: api/rooms
        [HttpPost]
        public async Task<ActionResult<Room>> CreateRoom([FromBody] Room room)
        {
            if (await _context.Rooms.AnyAsync(r => r.RoomCode == room.RoomCode))
            {
                return BadRequest(new { message = "Mã phòng đã tồn tại!" });
            }

            room.CreatedDate = DateTime.Now;
            if (string.IsNullOrEmpty(room.Status))
            {
                room.Status = "AVAILABLE";
            }

            _context.Rooms.Add(room);
            await _context.SaveChangesAsync();

            return CreatedAtAction(nameof(GetRoom), new { id = room.Id }, room);
        }

        // PUT: api/rooms/5
        [HttpPut("{id}")]
        public async Task<IActionResult> UpdateRoom(int id, [FromBody] Room roomInput)
        {
            var room = await _context.Rooms.FindAsync(id);
            if (room == null) return NotFound(new { message = "Không tìm thấy phòng" });

            room.RoomCode = roomInput.RoomCode;
            room.RoomName = roomInput.RoomName;
            room.Price = roomInput.Price;
            room.Description = roomInput.Description;
            if (!string.IsNullOrEmpty(roomInput.ImageUrl)) room.ImageUrl = roomInput.ImageUrl;
            if (!string.IsNullOrEmpty(roomInput.Status)) room.Status = roomInput.Status;

            await _context.SaveChangesAsync();
            return NoContent();
        }

        // DELETE: api/rooms/5
        [HttpDelete("{id}")]
        public async Task<IActionResult> DeleteRoom(int id)
        {
            var room = await _context.Rooms.FindAsync(id);
            if (room == null) return NotFound(new { message = "Không tìm thấy phòng" });

            _context.Rooms.Remove(room);
            await _context.SaveChangesAsync();
            return NoContent();
        }
    }
}
