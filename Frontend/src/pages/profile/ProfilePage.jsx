import { useState, useEffect } from 'react';
import { useAuth } from '../../contexts/AuthContext';
import UserService from '../../services/UserService';
import AuthService from '../../services/AuthService';
import { User, Lock, Camera, Eye, EyeOff } from 'lucide-react';
import Input from '../../components/ui/Input';
import { toast } from 'react-hot-toast';
import Button from '../../components/ui/Button';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import UploadService from '../../services/UploadService';
import imageCompression from 'browser-image-compression';
import LocationService from '../../services/LocationService';
import MembershipCard from './components/MembershipCard';

export default function ProfilePage() {
  const { user, updateUser } = useAuth();
  const [activeTab, setActiveTab] = useState('profile');
  const [isSubmitting, setIsSubmitting] = useState(false);
  const [profileData, setProfileData] = useState({
    fullName: '', phoneNumber: '', gender: '', dateOfBirth: '', avatarUrl: ''
  });
  const [errors, setErrors] = useState({});
  const [passwordData, setPasswordData] = useState({
    oldPassword: '', newPassword: '', confirmPassword: ''
  });
  const [passwordErrors, setPasswordErrors] = useState({});
  const [isChangingPassword, setIsChangingPassword] = useState(false);

  const [showOldPassword, setShowOldPassword] = useState(false);
  const [showNewPassword, setShowNewPassword] = useState(false);
  const [showConfirmPassword, setShowConfirmPassword] = useState(false);

  // States cho địa chỉ
  const [provinces, setProvinces] = useState([]);
  const [districts, setDistricts] = useState([]);
  const [wards, setWards] = useState([]);
  const [selectedProvince, setSelectedProvince] = useState("");
  const [selectedDistrict, setSelectedDistrict] = useState("");
  const [selectedWard, setSelectedWard] = useState("");
  const [detailedAddress, setDetailedAddress] = useState("");

  // Fetch tỉnh/thành
  useEffect(() => {
    LocationService.getProvinces()
      .then(res => {
        if (res.data) setProvinces(res.data);
      })
      .catch(err => console.error("Error fetching provinces:", err));
  }, []);

  // Fetch quận/huyện khi tỉnh đổi
  useEffect(() => {
    if (selectedProvince) {
      LocationService.getDistricts(selectedProvince)
        .then(res => {
          setDistricts(res.data || []);
          if (user && String(user.toProvinceId) === String(selectedProvince) && user.toDistrictId) {
            setSelectedDistrict(user.toDistrictId);
          } else {
            setSelectedDistrict("");
            setWards([]);
            setSelectedWard("");
          }
        })
        .catch(err => console.error("Error fetching districts:", err));
    } else {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setDistricts([]);
      setWards([]);
      setSelectedDistrict("");
      setSelectedWard("");
    }
  }, [selectedProvince, user]);

  // Fetch phường/xã khi quận đổi
  useEffect(() => {
    if (selectedDistrict) {
      LocationService.getWards(selectedDistrict)
        .then(res => {
          setWards(res.data || []);
          if (user && String(user.toDistrictId) === String(selectedDistrict) && user.toWardCode) {
            setSelectedWard(user.toWardCode);
          } else {
            setSelectedWard("");
          }
        })
        .catch(err => console.error("Error fetching wards:", err));
    } else {
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setWards([]);
      setSelectedWard("");
    }
  }, [selectedDistrict, user]);

  useEffect(() => {
    if (user) {
      // Đồng bộ form khi hồ sơ từ API thay đổi.
      // eslint-disable-next-line react-hooks/set-state-in-effect
      setProfileData({
        fullName: user.fullName || '',
        phoneNumber: user.phoneNumber || '',
        gender: user.gender || '',
        dateOfBirth: user.dateOfBirth ? user.dateOfBirth.substring(0, 10) : '',
        avatarUrl: user.avatarUrl || '',
      });
      if (user.toProvinceId) {
        setSelectedProvince(user.toProvinceId);
        setDetailedAddress(user.detailedAddress || "");
      }
    }
    setErrors({});
  }, [user]);

  const [isUploading, setIsUploading] = useState(false);

  const handleAvatarChange = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    try {
      setIsUploading(true);
      // Giới hạn 1MB theo yêu cầu
      const options = {
        maxSizeMB: 1,
        maxWidthOrHeight: 1024,
        useWebWorker: true,
      };

      const compressedFile = await imageCompression(file, options);

      // Gọi API trực tiếp cập nhật vào CSDL
      const url = await UploadService.uploadUserImage(user.id, compressedFile);

      toast.success('Tải ảnh đại diện thành công!');
      updateUser({ ...user, avatarUrl: url }); // Cập nhật ngay giao diện

    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi tải ảnh lên');
    } finally {
      setIsUploading(false);
    }
  };

  const handleProfileChange = (event) => {
    const { name, value } = event.target;
    setProfileData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra thông tin hồ sơ bắt buộc trước khi cập nhật.
  const onSubmit = async (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (!profileData.fullName.trim()) validationErrors.fullName = 'Vui lòng nhập họ tên';
    if (!profileData.phoneNumber.trim()) validationErrors.phoneNumber = 'Vui lòng nhập SĐT';
    if (Object.keys(validationErrors).length > 0) {
      setErrors(validationErrors);
      return;
    }
    try {
      setIsSubmitting(true);
      // Giữ lại các trường không cho sửa hoặc backend cần
      const payload = {
        ...profileData,
        username: user.username,
        email: user.email,
        branchId: user.branch?.id,
        toProvinceId: selectedProvince ? parseInt(selectedProvince) : null,
        toDistrictId: selectedDistrict ? parseInt(selectedDistrict) : null,
        toWardCode: selectedWard ? selectedWard.toString() : null,
        detailedAddress: detailedAddress ? detailedAddress : null
      };

      const res = await UserService.update(user.id, payload);
      toast.success('Cập nhật hồ sơ thành công!');

      // Update global context user
      const updatedUser = res?.data ?? res?.result;
      if (updatedUser) updateUser(updatedUser);
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra khi cập nhật hồ sơ');
    } finally {
      setIsSubmitting(false);
    }
  };

  const handlePasswordChange = (event) => {
    const { name, value } = event.target;
    setPasswordData((current) => ({ ...current, [name]: value }));
    setPasswordErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra mật khẩu cũ, mật khẩu mới và xác nhận mật khẩu.
  const onPasswordSubmit = async (event) => {
    event.preventDefault();
    const validationErrors = {};
    if (!passwordData.oldPassword) {
      validationErrors.oldPassword = 'Vui lòng nhập mật khẩu cũ';
    } else if (passwordData.oldPassword.length < 6) {
      validationErrors.oldPassword = 'Mật khẩu phải từ 6 ký tự trở lên';
    }
    if (!passwordData.newPassword) {
      validationErrors.newPassword = 'Vui lòng nhập mật khẩu mới';
    } else if (passwordData.newPassword.length < 6) {
      validationErrors.newPassword = 'Mật khẩu mới phải từ 6 ký tự trở lên';
    }
    if (!passwordData.confirmPassword) {
      validationErrors.confirmPassword = 'Vui lòng xác nhận mật khẩu mới';
    } else if (passwordData.confirmPassword !== passwordData.newPassword) {
      validationErrors.confirmPassword = 'Mật khẩu xác nhận không khớp';
    }
    if (Object.keys(validationErrors).length > 0) {
      setPasswordErrors(validationErrors);
      return;
    }
    try {
      setIsChangingPassword(true);
      const payload = {
        username: user.username,
        oldPassword: passwordData.oldPassword,
        newPassword: passwordData.newPassword
      };

      const res = await AuthService.changePassword(user.id, payload);
      if (res.success || res.status === 200 || res.data) {
        toast.success('Đổi mật khẩu thành công!');
        setPasswordData({ oldPassword: '', newPassword: '', confirmPassword: '' });
        setPasswordErrors({});
      } else {
        toast.error(res.message || 'Đổi mật khẩu thất bại');
      }
    } catch (error) {
      console.error(error);
      toast.error(error.response?.data?.message || 'Có lỗi xảy ra khi đổi mật khẩu');
    } finally {
      setIsChangingPassword(false);
    }
  };

  if (!user) {
    return <div className="py-20 flex justify-center"><LoadingSpinner /></div>;
  }

  return (
    <div className="container mx-auto px-4 py-8 max-w-6xl">
      <div className="flex flex-col md:flex-row gap-8">

        {/* Sidebar */}
        <div className="w-full md:w-1/4">
          <div className="bg-white rounded-luxury shadow-card p-6 flex flex-col items-center">
            <div className="relative mb-4 group cursor-pointer" onClick={() => document.getElementById('avatarUpload').click()}>
              <div className="w-24 h-24 rounded-full overflow-hidden bg-slate-100 border-2 border-primary/10 flex-shrink-0 relative">
                {isUploading ? (
                  <div className="absolute inset-0 flex items-center justify-center bg-white/70">
                    <LoadingSpinner size="sm" />
                  </div>
                ) : null}
                {user.avatarUrl ? (
                  <img src={user.avatarUrl} alt="Avatar" className="w-full h-full object-cover" />
                ) : (
                  <div className="w-full h-full flex justify-center items-center text-3xl font-bold text-slate-300">
                    {(user.fullName || user.username || 'U').charAt(0).toUpperCase()}
                  </div>
                )}
                <div className="absolute inset-0 bg-black/40 flex items-center justify-center opacity-0 group-hover:opacity-100 transition-opacity">
                  <Camera size={24} className="text-white" />
                </div>
              </div>
              <input type="file" id="avatarUpload" className="hidden" accept="image/*" onChange={handleAvatarChange} />
            </div>
            <h2 className="text-xl font-bold text-gray-800  text-center">{user.fullName || user.username}</h2>
            <p className="text-sm text-gray-500 mb-6">{user.email}</p>

            <div className="w-full space-y-2">
              <button
                onClick={() => setActiveTab('profile')}
                className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-colors ${activeTab === 'profile' ? 'bg-primary text-white' : 'text-gray-600 hover:bg-slate-50'}`}
              >
                <User size={18} /> Hồ sơ của tôi
              </button>
              <button
                onClick={() => setActiveTab('password')}
                className={`w-full flex items-center gap-3 px-4 py-3 rounded-lg font-medium transition-colors ${activeTab === 'password' ? 'bg-primary text-white' : 'text-gray-600 hover:bg-slate-50'}`}
              >
                <Lock size={18} /> Đổi mật khẩu
              </button>
            </div>
          </div>
        </div>

        {/* Main Content */}
        <div className="w-full md:w-3/4">
          <div className="bg-white rounded-luxury shadow-card p-6 md:p-8">
            {activeTab === 'profile' && (
              <>
                <h1 className="text-2xl font-bold text-gray-800  mb-6 border-b border-gray-100 pb-4">Hồ sơ của tôi</h1>
                <MembershipCard rank={user.rank} totalSpent={user.totalSpent} />
                <form onSubmit={onSubmit} className="space-y-5 max-w-2xl">

                  <div className="hidden">
                    {/* Giấu field avatarUrl URL đi vì đã click thẳng vào Avatar để tải lên */}
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">Họ và tên *</label>
                      <input
                        name="fullName"
                        value={profileData.fullName}
                        onChange={handleProfileChange}
                        className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
                      />
                      {errors.fullName && <p className="text-danger text-xs mt-1">{errors.fullName}</p>}
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">Số điện thoại *</label>
                      <input
                        name="phoneNumber"
                        value={profileData.phoneNumber}
                        onChange={handleProfileChange}
                        className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
                      />
                      {errors.phoneNumber && <p className="text-danger text-xs mt-1">{errors.phoneNumber}</p>}
                    </div>
                  </div>

                  <div className="grid grid-cols-1 md:grid-cols-2 gap-5">
                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">Giới tính</label>
                      <select
                        name="gender"
                        value={profileData.gender}
                        onChange={handleProfileChange}
                        className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
                      >
                        <option value="">-- Chọn giới tính --</option>
                        <option value="Male">Nam</option>
                        <option value="Female">Nữ</option>
                        <option value="Other">Khác</option>
                      </select>
                    </div>

                    <div>
                      <label className="block text-sm font-medium text-gray-700 mb-1">Ngày sinh</label>
                      <input
                        type="date"
                        name="dateOfBirth"
                        value={profileData.dateOfBirth}
                        onChange={handleProfileChange}
                        className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary"
                      />
                    </div>
                  </div>

                  <div className="pt-4 border-t border-gray-100">
                    <h3 className="text-lg font-semibold text-gray-800  mb-4">Địa chỉ nhận hàng (Mặc định)</h3>
                    <div className="space-y-4 bg-gray-50 p-5 rounded-luxury border border-gray-100">
                      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1"> Tỉnh/Thành phố </label>
                          <select
                            className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary text-sm"
                            value={selectedProvince}
                            onChange={(e) => setSelectedProvince(e.target.value)}
                          >
                            <option value="">Chọn Tỉnh/Thành</option>
                            {provinces.map(p => (
                              <option key={p.ProvinceID} value={p.ProvinceID}>{p.ProvinceName}</option>
                            ))}
                          </select>
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1"> Quận/Huyện </label>
                          <select
                            className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary text-sm"
                            value={selectedDistrict}
                            onChange={(e) => setSelectedDistrict(e.target.value)}
                            disabled={!selectedProvince}
                          >
                            <option value="">Chọn Quận/Huyện</option>
                            {districts.map(d => (
                              <option key={d.DistrictID} value={d.DistrictID}>{d.DistrictName}</option>
                            ))}
                          </select>
                        </div>
                        <div>
                          <label className="block text-sm font-medium text-gray-700 mb-1"> Phường/Xã </label>
                          <select
                            className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary text-sm"
                            value={selectedWard}
                            onChange={(e) => setSelectedWard(e.target.value)}
                            disabled={!selectedDistrict}
                          >
                            <option value="">Chọn Phường/Xã</option>
                            {wards.map(w => (
                              <option key={w.WardCode} value={w.WardCode}>{w.WardName}</option>
                            ))}
                          </select>
                        </div>
                      </div>
                      <div>
                        <label className="block text-sm font-medium text-gray-700 mb-1"> Số nhà, tên đường </label>
                        <input
                          type="text"
                          className="w-full px-3 py-2.5 border border-gray-300 rounded-luxury focus:ring-primary focus:border-primary text-sm"
                          placeholder="Ví dụ: Số 1 Đại Cồ Việt..."
                          value={detailedAddress}
                          onChange={(e) => setDetailedAddress(e.target.value)}
                        />
                      </div>
                    </div>
                  </div>

                  <div className="pt-4 border-t border-gray-100">
                    <Button type="submit" isLoading={isSubmitting} className="min-w-[150px]">
                      Lưu thay đổi
                    </Button>
                  </div>
                </form>
              </>
            )}

            {activeTab === 'password' && (
              <>
                <h1 className="text-2xl font-bold text-gray-800  mb-6 border-b border-gray-100 pb-4">Đổi mật khẩu</h1>
                <form onSubmit={onPasswordSubmit} className="space-y-5 max-w-xl">
                  <Input
                    label="Mật khẩu cũ *"
                    type={showOldPassword ? 'text' : 'password'}
                    icon={Lock}
                    placeholder="Nhập mật khẩu cũ"
                    name="oldPassword"
                    value={passwordData.oldPassword}
                    onChange={handlePasswordChange}
                    error={passwordErrors.oldPassword}
                    rightElement={
                      <button
                        type="button"
                        className="text-gray-400 hover:text-primary transition-colors focus:outline-none"
                        onClick={() => setShowOldPassword(!showOldPassword)}
                      >
                        {showOldPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                      </button>
                    }
                  />

                  <Input
                    label="Mật khẩu mới *"
                    type={showNewPassword ? 'text' : 'password'}
                    icon={Lock}
                    placeholder="Nhập mật khẩu mới"
                    name="newPassword"
                    value={passwordData.newPassword}
                    onChange={handlePasswordChange}
                    error={passwordErrors.newPassword}
                    rightElement={
                      <button
                        type="button"
                        className="text-gray-400 hover:text-primary transition-colors focus:outline-none"
                        onClick={() => setShowNewPassword(!showNewPassword)}
                      >
                        {showNewPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                      </button>
                    }
                  />

                  <Input
                    label="Xác nhận mật khẩu mới *"
                    type={showConfirmPassword ? 'text' : 'password'}
                    icon={Lock}
                    placeholder="Xác nhận mật khẩu mới"
                    name="confirmPassword"
                    value={passwordData.confirmPassword}
                    onChange={handlePasswordChange}
                    error={passwordErrors.confirmPassword}
                    rightElement={
                      <button
                        type="button"
                        className="text-gray-400 hover:text-primary transition-colors focus:outline-none"
                        onClick={() => setShowConfirmPassword(!showConfirmPassword)}
                      >
                        {showConfirmPassword ? <EyeOff size={20} /> : <Eye size={20} />}
                      </button>
                    }
                  />

                  <div className="pt-4 border-t border-gray-100">
                    <Button type="submit" isLoading={isChangingPassword} className="min-w-[150px]">
                      Cập nhật mật khẩu
                    </Button>
                  </div>
                </form>
              </>
            )}
          </div>
        </div>
      </div>
    </div>
  );
}
