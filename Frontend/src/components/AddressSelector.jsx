import { useState, useEffect } from 'react';
import { MapPin } from 'lucide-react';
import LocationService from '../services/LocationService';

const AddressSelector = ({ onAddressChange }) => {
  const [provinces, setProvinces] = useState([]);
  const [districts, setDistricts] = useState([]);
  const [wards, setWards] = useState([]);

  const [selectedProvince, setSelectedProvince] = useState('');
  const [selectedDistrict, setSelectedDistrict] = useState('');
  const [selectedWard, setSelectedWard] = useState('');

  const [loadingProvinces, setLoadingProvinces] = useState(false);
  const [loadingDistricts, setLoadingDistricts] = useState(false);
  const [loadingWards, setLoadingWards] = useState(false);

  // Fetch Provinces on component mount
  useEffect(() => {
    const fetchProvinces = async () => {
      setLoadingProvinces(true);
      try {
        const response = await LocationService.getProvinces();
        if (response.data) {
          setProvinces(response.data);
        }
      } catch (error) {
        console.error('Error fetching provinces:', error);
      } finally {
        setLoadingProvinces(false);
      }
    };
    fetchProvinces();
  }, []);

  // Fetch Districts when Province changes
  useEffect(() => {
    if (!selectedProvince) return;

    const fetchDistricts = async () => {
      setLoadingDistricts(true);
      try {
        const response = await LocationService.getDistricts(selectedProvince);
        if (response.data) {
          setDistricts(response.data);
        }
      } catch (error) {
        console.error('Error fetching districts:', error);
      } finally {
        setLoadingDistricts(false);
      }
    };
    fetchDistricts();
  }, [selectedProvince]);

  // Fetch Wards when District changes
  useEffect(() => {
    if (!selectedDistrict) return;

    const fetchWards = async () => {
      setLoadingWards(true);
      try {
        const response = await LocationService.getWards(selectedDistrict);
        if (response.data) {
          setWards(response.data);
        }
      } catch (error) {
        console.error('Error fetching wards:', error);
      } finally {
        setLoadingWards(false);
      }
    };
    fetchWards();
  }, [selectedDistrict]);

  // Handle changes
  const handleProvinceChange = (e) => {
    const pId = e.target.value;
    setSelectedProvince(pId);
    setDistricts([]);
    setSelectedDistrict('');
    setWards([]);
    setSelectedWard('');
    notifyParent(pId, '', '');
  };

  const handleDistrictChange = (e) => {
    const dId = e.target.value;
    setSelectedDistrict(dId);
    setWards([]);
    setSelectedWard('');
    notifyParent(selectedProvince, dId, '');
  };

  const handleWardChange = (e) => {
    const wCode = e.target.value;
    setSelectedWard(wCode);
    notifyParent(selectedProvince, selectedDistrict, wCode);
  };

  const notifyParent = (pId, dId, wCode) => {
    if (onAddressChange) {
      const pName = provinces.find(p => p.ProvinceID == pId)?.ProvinceName || '';
      const dName = districts.find(d => d.DistrictID == dId)?.DistrictName || '';
      const wName = wards.find(w => w.WardCode == wCode)?.WardName || '';

      onAddressChange({
        provinceId: pId,
        provinceName: pName,
        districtId: dId,
        districtName: dName,
        wardCode: wCode,
        wardName: wName
      });
    }
  };

  return (
    <div className="w-full bg-white p-6 rounded-xl border border-gray-100 shadow-sm">
      <div className="flex items-center gap-2 mb-4 text-gray-800">
        <MapPin size={20} className="text-blue-500" />
        <h3 className="font-semibold text-lg">Địa chỉ giao hàng</h3>
      </div>
      
      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        {/* Province Select */}
        <div className="flex flex-col gap-1.5">
          <label className="text-sm font-medium text-gray-600">Tỉnh / Thành phố</label>
          <select
            className="w-full px-4 py-2.5 rounded-lg border border-gray-200 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 bg-gray-50/50 transition-all disabled:opacity-50"
            value={selectedProvince}
            onChange={handleProvinceChange}
            disabled={loadingProvinces}
          >
            <option value="">Chọn Tỉnh / Thành phố</option>
            {provinces.map((p) => (
              <option key={p.ProvinceID} value={p.ProvinceID}>
                {p.ProvinceName}
              </option>
            ))}
          </select>
        </div>

        {/* District Select */}
        <div className="flex flex-col gap-1.5">
          <label className="text-sm font-medium text-gray-600">Quận / Huyện</label>
          <select
            className="w-full px-4 py-2.5 rounded-lg border border-gray-200 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 bg-gray-50/50 transition-all disabled:opacity-50"
            value={selectedDistrict}
            onChange={handleDistrictChange}
            disabled={!selectedProvince || loadingDistricts}
          >
            <option value="">Chọn Quận / Huyện</option>
            {districts.map((d) => (
              <option key={d.DistrictID} value={d.DistrictID}>
                {d.DistrictName}
              </option>
            ))}
          </select>
        </div>

        {/* Ward Select */}
        <div className="flex flex-col gap-1.5">
          <label className="text-sm font-medium text-gray-600">Phường / Xã</label>
          <select
            className="w-full px-4 py-2.5 rounded-lg border border-gray-200 focus:outline-none focus:ring-2 focus:ring-blue-500/20 focus:border-blue-500 bg-gray-50/50 transition-all disabled:opacity-50"
            value={selectedWard}
            onChange={handleWardChange}
            disabled={!selectedDistrict || loadingWards}
          >
            <option value="">Chọn Phường / Xã</option>
            {wards.map((w) => (
              <option key={w.WardCode} value={w.WardCode}>
                {w.WardName}
              </option>
            ))}
          </select>
        </div>
      </div>
    </div>
  );
};

export default AddressSelector;
