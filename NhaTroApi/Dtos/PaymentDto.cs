namespace NhaTroApi.Dtos
{
    public class CreatePaymentDto
    {
        public int BookingId { get; set; }
        public decimal Amount { get; set; }
        public string PaymentMethod { get; set; } = "BANK_TRANSFER"; // VNPAY | MOMO | BANK_TRANSFER | CASH
    }
}
