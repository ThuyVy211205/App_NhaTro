namespace NhaTroApi.Dtos
{
    public class CreateBookingDto
    {
        public int UserId { get; set; }
        public int RoomId { get; set; }
    }

    public class CancelBookingDto
    {
        public int BookingId { get; set; }
    }
}
