using Microsoft.AspNetCore.Mvc;
using Microsoft.EntityFrameworkCore;
using NhaTroApi.Data;
using NhaTroApi.Dtos;

namespace NhaTroApi.Controllers
{
    [Route("api/[controller]")]
    [ApiController]
    public class DashboardController : ControllerBase
    {
        private readonly NhaTroDbContext _context;

        public DashboardController(NhaTroDbContext context)
        {
            _context = context;
        }

        // GET: api/dashboard/statistics
        [HttpGet("statistics")]
        public async Task<ActionResult<DashboardStatisticsDto>> GetStatistics()
        {
            var now = DateTime.Now;
            var today = now.Date;
            var startOfMonth = new DateTime(now.Year, now.Month, 1);
            var startOfYear = new DateTime(now.Year, 1, 1);

            int totalRooms = await _context.Rooms.CountAsync();
            int availableRooms = await _context.Rooms.CountAsync(r => r.Status == "AVAILABLE");
            int bookedRooms = await _context.Rooms.CountAsync(r => r.Status == "BOOKED");
            int occupiedRooms = await _context.Rooms.CountAsync(r => r.Status == "OCCUPIED");

            var successPayments = _context.Payments.Where(p => p.Status == "SUCCESS");

            decimal totalRevenue = await successPayments.SumAsync(p => p.Amount);

            decimal todayRevenue = await successPayments
                .Where(p => p.PaymentDate >= today)
                .SumAsync(p => p.Amount);

            decimal currentMonthRevenue = await successPayments
                .Where(p => p.PaymentDate >= startOfMonth)
                .SumAsync(p => p.Amount);

            decimal currentYearRevenue = await successPayments
                .Where(p => p.PaymentDate >= startOfYear)
                .SumAsync(p => p.Amount);

            var stats = new DashboardStatisticsDto
            {
                TotalRooms = totalRooms,
                AvailableRooms = availableRooms,
                BookedRooms = bookedRooms,
                OccupiedRooms = occupiedRooms,
                TotalRevenue = totalRevenue,
                TodayRevenue = todayRevenue,
                CurrentMonthRevenue = currentMonthRevenue,
                CurrentYearRevenue = currentYearRevenue
            };

            return Ok(stats);
        }
    }
}
