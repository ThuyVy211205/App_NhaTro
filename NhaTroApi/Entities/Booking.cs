using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace NhaTroApi.Entities
{
    [Table("Bookings")]
    public class Booking
    {
        [Key]
        public int Id { get; set; }

        public int UserId { get; set; }
        public int RoomId { get; set; }

        public DateTime BookingDate { get; set; } = DateTime.Now;

        [Column(TypeName = "decimal(18,2)")]
        public decimal DepositAmount { get; set; }

        [Required, MaxLength(20)]
        public string Status { get; set; } = "PENDING_PAYMENT"; // PENDING_PAYMENT | PAID | CANCELLED

        [ForeignKey("UserId")]
        public virtual User? User { get; set; }

        [ForeignKey("RoomId")]
        public virtual Room? Room { get; set; }

        public virtual Payment? Payment { get; set; }
    }
}
