import Modal from '../../../../components/ui/Modal';
import Button from '../../../../components/ui/Button';

export default function UserDetailModal({ isOpen, onClose, user }) {
  if (!user) return null;

  return (
    <Modal isOpen={isOpen} onClose={onClose} title="Chi tiết Người Dùng">
      <div className="py-2 space-y-3 font-sans text-sm text-gray-700">
        <div className="flex items-center gap-4 mb-4 pb-4 border-b border-gray-100">
          <div className="w-16 h-16 rounded-full bg-slate-100 flex-shrink-0 overflow-hidden border border-gray-200">
            {user.avatarUrl ? (
              <img src={user.avatarUrl} alt="Avatar" className="w-full h-full object-cover" />
            ) : (
              <div className="w-full h-full flex items-center justify-center text-slate-400 font-bold text-xl">
                {(user.fullName || user.username || 'U').charAt(0).toUpperCase()}
              </div>
            )}
          </div>
          <div>
            <h3 className="text-lg font-bold text-primary">{user.fullName || user.username || '--'}</h3>
            <p className="text-gray-500">{user.email}</p>
          </div>
        </div>
        <div className="grid grid-cols-2 gap-4">
          <div>
            <p className="text-gray-500 font-medium">Họ tên</p>
            <p className="font-semibold text-primary">{user.fullName || user.username || '--'}</p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Username</p>
            <p className="font-semibold text-primary">{user.username || '--'}</p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Email</p>
            <p className="font-semibold text-primary">{user.email || '--'}</p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Số điện thoại</p>
            <p className="font-semibold text-primary">{user.phoneNumber || '--'}</p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Giới tính</p>
            <p className="font-semibold text-primary">
              {user.gender === 'Male' ? 'Nam' : user.gender === 'Female' ? 'Nữ' : user.gender === 'Other' ? 'Khác' : '--'}
            </p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Ngày sinh</p>
            <p className="font-semibold text-primary">
              {user.dateOfBirth ? new Date(user.dateOfBirth).toLocaleDateString('vi-VN') : '--'}
            </p>
          </div>
          <div>
            <p className="text-sm text-gray-500 mb-1">Vai trò</p>
            <p className="font-semibold text-primary">{user.role || 'CUSTOMER'}</p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Chi nhánh</p>
            <p className="font-semibold text-primary">{user.branch?.name || user.branch?.id || '--'}</p>
          </div>
          <div>
            <p className="text-gray-500 font-medium">Trạng thái</p>
            <p className={`font-semibold ${user.isActive !== false ? 'text-green-600' : 'text-danger'}`}>
              {user.isActive !== false ? 'Đang hoạt động' : 'Bị khóa'}
            </p>
          </div>
        </div>
      </div>
      <div className="mt-6 flex justify-end">
        <Button onClick={onClose}>Đóng</Button>
      </div>
    </Modal>
  );
}
