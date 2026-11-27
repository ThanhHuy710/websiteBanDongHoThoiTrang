import { Lock, Unlock, Search, Users, Edit, Eye, Filter } from 'lucide-react';
import LoadingSpinner from '../../../components/ui/LoadingSpinner';
import Badge from '../../../components/ui/Badge';
import Button from '../../../components/ui/Button';
import Modal from '../../../components/ui/Modal';
import useUserManagement from './hooks/useUserManagement';
import UserDetailModal from './components/UserDetailModal';
import UserFormModal from './components/UserFormModal';
import UserFilter from './components/UserFilter';
import Pagination from '../../../components/ui/Pagination';

export default function UserList() {
  const {
    users,
    branches,
    loading,
    search,
    setSearch,
    filters,
    isFilterOpen,
    setIsFilterOpen,
    handleFilterChange,
    clearFilters,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    isDetailModalOpen,
    setIsDetailModalOpen,
    isFormModalOpen,
    setIsFormModalOpen,
    isStatusModalOpen,
    setIsStatusModalOpen,
    isDeleteModalOpen,
    setIsDeleteModalOpen,
    selectedUser,
    isSubmitting,
    handleSearch,
    handleToggleStatus,
    handleDelete,
    handleSaveUser,
    openDetail,
    openForm,
    openToggleStatus
  } = useUserManagement();

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Header & Search */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <div className="w-10 h-10 bg-blue-50 text-primary rounded-xl flex items-center justify-center">
              <Users size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl font-bold text-primary">Quản lý Người dùng</h2>
              <p className="text-sm text-gray-500 font-sans">Quản lý tài khoản và phân quyền hệ thống</p>
            </div>
          </div>

          <form onSubmit={handleSearch} className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-between">
            <div className="flex justify-center flex-1 w-full">
              <div className="relative w-full max-w-md">
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="text"
                  placeholder="Tìm kiếm người dùng (tên, email)..."
                  value={search}
                  onChange={(e) => setSearch(e.target.value)}
                  className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
                />
              </div>
            </div>
            
            <div className="flex flex-wrap md:flex-nowrap gap-3 shrink-0 w-full md:w-auto justify-end">
              <button
                type="button"
                onClick={() => setIsFilterOpen(true)}
                className="flex items-center gap-2 px-5 py-2.5 border-2 border-slate-300 text-slate-700 bg-slate-50 rounded-lg hover:bg-slate-100 hover:border-slate-400 transition-all font-semibold text-sm outline-none shadow-sm"
              >
                <Filter size={18} />
                Bộ lọc Nâng Cao
              </button>
            </div>
          </form>
        </div>
      </div>

      {/* Content */}
      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        {loading ? (
          <div className="flex-1 flex justify-center items-center py-20">
            <LoadingSpinner />
          </div>
        ) : (
          <div className="overflow-auto flex-1 custom-scrollbar">
            <table className="w-full text-left border-collapse min-w-[800px]">
              <thead className="sticky top-0 bg-slate-50 z-10 shadow-sm">
                <tr className="bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
                  <th className="py-4 px-5 font-semibold">Họ tên</th>
                  <th className="py-4 px-5 font-semibold">Email</th>
                  <th className="py-4 px-5 font-semibold">Số điện thoại</th>
                  <th className="py-4 px-5 font-semibold">Vai trò</th>
                  <th className="py-4 px-5 font-semibold">Trạng thái</th>
                  <th className="py-4 px-5 font-semibold text-center w-36">Thao tác</th>
                </tr>
              </thead>
              <tbody className="text-sm font-sans divide-y divide-gray-100">
                {users.length > 0 ? users.map((user) => (
                  <tr key={user.id} className="hover:bg-slate-50/80 transition-colors">
                    <td className="py-3 px-5">
                      <div className="flex items-center gap-3">
                        <div className="w-8 h-8 rounded-full bg-slate-100 overflow-hidden flex-shrink-0 border border-gray-200">
                          {user.avatarUrl ? (
                            <img src={user.avatarUrl} alt="" className="w-full h-full object-cover" />
                          ) : (
                            <div className="w-full h-full flex items-center justify-center text-slate-400 font-bold text-xs">
                              {(user.fullName || user.username || 'U').charAt(0).toUpperCase()}
                            </div>
                          )}
                        </div>
                        <span className="font-medium text-gray-800">
                          {user.fullName || user.username || 'Chưa cập nhật'}
                        </span>
                      </div>
                    </td>
                    <td className="py-3 px-5 text-gray-600">{user.email}</td>
                    <td className="py-3 px-5 text-gray-600">{user.phoneNumber || '--'}</td>
                    <td className="py-3 px-5">
                      <Badge variant={user.role === 'ADMIN' ? 'danger' : (user.role === 'STAFF' ? 'warning' : 'default')}>
                        {user.role || 'CUSTOMER'}
                      </Badge>
                    </td>
                    <td className="py-3 px-5">
                      <Badge variant={user.isActive !== false ? 'success' : 'danger'}>
                        {user.isActive !== false ? 'Hoạt động' : 'Bị khóa'}
                      </Badge>
                    </td>
                    <td className="py-3 px-5 text-center">
                      <div className="flex justify-center items-center gap-1">
                        <button
                          onClick={() => openDetail(user)}
                          className="p-1.5 text-gray-400 hover:text-primary transition-colors"
                          title="Xem chi tiết"
                        >
                          <Eye size={16} />
                        </button>
                        <button
                          onClick={() => openForm(user)}
                          className="p-1.5 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                          title="Chỉnh sửa"
                        >
                          <Edit size={16} />
                        </button>
                        <button
                          onClick={() => openToggleStatus(user)}
                          className={`p-1.5 rounded-lg transition-colors ${user.isActive !== false
                            ? 'text-warning hover:bg-yellow-50'
                            : 'text-green-600 hover:bg-green-50'
                            }`}
                          title={user.isActive !== false ? 'Khóa tài khoản' : 'Mở khóa tài khoản'}
                        >
                          {user.isActive !== false ? <Lock size={16} /> : <Unlock size={16} />}
                        </button>
                      </div>
                    </td>
                  </tr>
                )) : (
                  <tr>
                    <td colSpan="6" className="py-16 text-center">
                      <div className="flex flex-col items-center justify-center text-gray-400">
                        <Users size={48} strokeWidth={1} className="mb-4 text-gray-300" />
                        <p className="text-base font-medium">Không tìm thấy người dùng nào</p>
                      </div>
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        )}

        {/* Pagination */}
        <div className="shrink-0 p-4 border-t border-slate-200 bg-white">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={limit}
            onChangePage={setPage}
            onChangeLimit={setLimit}
          />
        </div>
      </div>

      <UserDetailModal
        isOpen={isDetailModalOpen}
        onClose={() => setIsDetailModalOpen(false)}
        user={selectedUser}
      />

      <UserFormModal
        isOpen={isFormModalOpen}
        onClose={() => setIsFormModalOpen(false)}
        user={selectedUser}
        onSave={handleSaveUser}
        isSubmitting={isSubmitting}
        branches={branches}
      />

      {/* Status Toggle Confirm Modal */}
      <Modal
        isOpen={isStatusModalOpen}
        onClose={() => !isSubmitting && setIsStatusModalOpen(false)}
        title="Xác nhận thao tác"
      >
        <div className="py-2">
          <p className="text-gray-700 font-sans text-base">
            Bạn có chắc muốn <strong className={selectedUser?.isActive !== false ? "text-danger" : "text-green-600"}>{selectedUser?.isActive !== false ? 'khóa' : 'mở khóa'}</strong> tài khoản <strong className="text-primary">{selectedUser?.email}</strong> không?
          </p>
          {selectedUser?.isActive !== false && (
            <div className="mt-4 p-3 bg-red-50 border border-red-100 rounded-lg">
              <p className="text-sm text-danger font-medium flex items-center gap-2">
                <Lock size={16} /> Lưu ý
              </p>
              <p className="text-sm text-red-700 mt-1">
                Tài khoản bị khóa sẽ không thể đăng nhập và thực hiện bất kỳ thao tác nào trên hệ thống.
              </p>
            </div>
          )}
        </div>
        <div className="flex justify-end gap-3 mt-6">
          <Button variant="outline" onClick={() => setIsStatusModalOpen(false)} disabled={isSubmitting}>Hủy bỏ</Button>
          <Button variant={selectedUser?.isActive !== false ? 'danger' : 'primary'} onClick={handleToggleStatus} isLoading={isSubmitting} className="min-w-[120px]">
            {selectedUser?.isActive !== false ? 'Khóa tài khoản' : 'Mở khóa'}
          </Button>
        </div>
      </Modal>

      {/* Delete Confirm Modal */}
      <Modal
        isOpen={isDeleteModalOpen}
        onClose={() => !isSubmitting && setIsDeleteModalOpen(false)}
        title="Xóa người dùng"
      >
        <div className="py-2">
          <p className="text-gray-700 font-sans text-base">
            Bạn có chắc muốn xóa mềm người dùng <strong className="text-primary">{selectedUser?.email}</strong>?
          </p>
          <p className="text-sm text-gray-500 mt-1">Dữ liệu vẫn được giữ trong database (deleted_at).</p>
        </div>
        <div className="flex justify-end gap-3 mt-6">
          <Button variant="outline" onClick={() => setIsDeleteModalOpen(false)} disabled={isSubmitting}>Hủy bỏ</Button>
          <Button variant="danger" onClick={handleDelete} isLoading={isSubmitting}>Xóa mềm</Button>
        </div>
      </Modal>

      <UserFilter
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        filters={filters}
        handleFilterChange={handleFilterChange}
        clearFilters={clearFilters}
      />
    </div>
  );
}
