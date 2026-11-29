using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace NhaTroApi.Entities
{
    [Table("Payments")]
    public class Payment
    {
        [Key]
        public int Id { get; set; }

        public int BookingId { get; set; }

        [Column(TypeName = "decimal(18,2)")]
        public decimal Amount { get; set; }

        [Required, MaxLength(50)]
        public string PaymentMethod { get; set; } = "BANK_TRANSFER"; // VNPAY | MOMO | BANK_TRANSFER | CASH

        public DateTime PaymentDate { get; set; } = DateTime.Now;

        [Required, MaxLength(20)]
        public string Status { get; set; } = "SUCCESS"; // SUCCESS | FAILED

        [ForeignKey("BookingId")]
        public virtual Booking? Booking { get; set; }
    }
}
