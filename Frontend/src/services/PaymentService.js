import api from '../configs/axios';

const createPaymentUrl = (orderId, amount) => {
  return api.get('/payment/vnpay/create-url', {
    params: { orderId, amount },
  });
};

const PaymentService = {
  createPaymentUrl,
};

export default PaymentService;
