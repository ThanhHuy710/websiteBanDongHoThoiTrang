import api from '../configs/axios';

const LocationService = {
  getProvinces: () => {
    return api.get('/locations/provinces');
  },
  getDistricts: (provinceId) => {
    return api.get('/locations/districts', { params: { provinceId } });
  },
  getWards: (districtId) => {
    return api.get('/locations/wards', { params: { districtId } });
  }
};

export default LocationService;
