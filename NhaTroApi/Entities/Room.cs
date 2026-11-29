using System.ComponentModel.DataAnnotations;
using System.ComponentModel.DataAnnotations.Schema;

namespace NhaTroApi.Entities
{
    [Table("Rooms")]
    public class Room
    {
        [Key]
        public int Id { get; set; }

        [Required, MaxLength(20)]
        public string RoomCode { get; set; } = string.Empty;

        [Required, MaxLength(100)]
        public string RoomName { get; set; } = string.Empty;

        [Column(TypeName = "decimal(18,2)")]
        public decimal Price { get; set; }

        public string? Description { get; set; }

        [MaxLength(500)]
        public string? ImageUrl { get; set; }

        [Required, MaxLength(20)]
        public string Status { get; set; } = "AVAILABLE"; // AVAILABLE | BOOKED

        public DateTime CreatedDate { get; set; } = DateTime.Now;
    }
}
