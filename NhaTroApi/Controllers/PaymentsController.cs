using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using NhaTroApi.Data;
using NhaTroApi.Dtos;
using NhaTroApi.Entities;

namespace NhaTroApi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class PaymentsController : ControllerBase
    {
        private readonly NhaTroDbContext _context;

        public PaymentsController(NhaTroDbContext context)
        {
            _context = context;
        }

        // GET: api/payments
        [HttpGet]
        public async Task<ActionResult<IEnumerable<object>>> GetPayments()
        {
            var result = await _context.Payments
                .Include(p => p.Booking)
                .ThenInclude(b => b!.Room)
                .Select(p => new
                {
                    p.Id,
                    p.BookingId,
                    RoomName = p.Booking != null && p.Booking.Room != null ? p.Booking.Room.RoomName : "",
                    p.Amount,
                    p.PaymentMethod,
                    p.PaymentDate,
                    p.Status
                })
                .ToListAsync();

            return Ok(result);
        }

        // POST: api/payments
        // Thanh toán cọc thành công -> Tạo Payment (SUCCESS), Cập nhật Booking (PAID), Cập nhật Room (BOOKED)
        [HttpPost]
        public async Task<ActionResult<Payment>> CreatePayment([FromBody] CreatePaymentDto model)
        {
            var booking = await _context.Bookings
                .Include(b => b.Room)
                .FirstOrDefaultAsync(b => b.Id == model.BookingId);

            if (booking == null) return NotFound(new { message = "Không tìm thấy đơn đặt phòng" });

            var payment = new Payment
            {
                BookingId = model.BookingId,
                Amount = model.Amount > 0 ? model.Amount : booking.DepositAmount,
                PaymentMethod = model.PaymentMethod,
                PaymentDate = DateTime.Now,
                Status = "SUCCESS"
            };

            booking.Status = "PAID";
            if (booking.Room != null)
            {
                booking.Room.Status = "BOOKED";
            }

            _context.Payments.Add(payment);
            await _context.SaveChangesAsync();

            return Ok(payment);
        }
    }
}
