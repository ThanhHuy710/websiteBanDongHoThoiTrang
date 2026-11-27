import api from '../configs/axios';

//tính phí ship
const ShippingService = {
  calculateFee: (data) => {
    return api.post(`/shipping/calculate-fee`, data, {
      withCredentials: true
    });
  }
};

export default ShippingService;
