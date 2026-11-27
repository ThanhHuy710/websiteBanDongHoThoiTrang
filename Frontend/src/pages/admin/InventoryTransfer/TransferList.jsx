import { Loader2, CheckCircle, Clock, XCircle, ArrowRight, Filter, Eye, RefreshCw } from 'lucide-react';
import Pagination from '../../../components/ui/Pagination';
import Modal from '../../../components/ui/Modal';
import TransferFilterSidebar from './components/TransferFilterSidebar';
import ConfirmModal from '../../../components/ui/ConfirmModal';
import useTransferManagement from './hooks/useTransferManagement';

//Luân chuyển nội bộ, danh sách phiếu luân chuyển, duyệt phiếu, xác nhận nhận hàng, bắt đầu vận chuyển
const TransferList = () => {
  // Lấy dữ liệu và handler từ hook quản lý luân chuyển kho.
  const {
    user, isAdmin, transfers, loading, page, setPage, limit, setLimit, totalPages, totalElements, submittingId,
    showFilter, setShowFilter, filters, setFilters, clearFilters,
    isDetailModalOpen, setIsDetailModalOpen, selectedTransfer, openDetail,
    handleConfirm, handleApprove, handleShip, handleCancel, confirmDialogProps,
  } = useTransferManagement();

  const renderStatus = (status) => {
    switch (status) {
      case 'PENDING':
        return <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-yellow-100 text-yellow-800"><Clock size={14} className="mr-1" /> Chờ duyệt</span>;
      case 'APPROVED':
        return <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-indigo-100 text-indigo-800"><CheckCircle size={14} className="mr-1" /> Đã duyệt</span>;
      case 'IN_TRANSIT':
        return <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-blue-100 text-blue-800"><Clock size={14} className="mr-1" /> Đang chuyển</span>;
      case 'COMPLETED':
        return <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-green-100 text-green-800"><CheckCircle size={14} className="mr-1" /> Đã nhận</span>;
      case 'CANCELLED':
        return <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-red-100 text-red-800"><XCircle size={14} className="mr-1" /> Đã hủy</span>;
      default:
        return <span className="inline-flex items-center px-2.5 py-0.5 rounded-full text-xs font-medium bg-gray-100 text-gray-800">{status}</span>;
    }
  };

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Header & Search */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <div className="w-10 h-10 bg-gold/10 text-gold rounded-xl flex items-center justify-center">
              <RefreshCw size={20} strokeWidth={2.5} />
            </div>
            <div>
              <h2 className="text-xl font-bold text-primary">Danh sách Phiếu Luân Chuyển</h2>
              <p className="text-sm text-gray-500 font-sans">Quản lý phiếu luân chuyển nội bộ</p>
            </div>
          </div>

          <div className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-end">
            <button 
              onClick={() => setShowFilter(true)} 
              className="flex items-center gap-2 px-5 py-2.5 border-2 border-slate-300 text-slate-700 bg-slate-50 rounded-lg hover:bg-slate-100 hover:border-slate-400 transition-all font-semibold text-sm outline-none shadow-sm"
            >
              <Filter size={18} />
              Bộ lọc Nâng Cao
            </button>
          </div>
        </div>
      </div>

      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        {loading ? (
          <div className="flex-1 flex justify-center items-center py-20">
            <Loader2 size={24} className="animate-spin text-primary" />
          </div>
        ) : (
          <div className="overflow-auto flex-1 custom-scrollbar">
            <table className="w-full text-left border-collapse min-w-[800px]">
              <thead className="sticky top-0 bg-slate-50 z-10 shadow-sm">
                <tr className="bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
                  <th className="px-6 py-4 font-semibold uppercase whitespace-nowrap">Mã Phiếu</th>
                  <th className="px-6 py-4 font-semibold uppercase min-w-[200px]">Hành trình</th>
                  <th className="px-6 py-4 font-semibold uppercase whitespace-nowrap">Trạng thái</th>
                  <th className="px-6 py-4 font-semibold uppercase whitespace-nowrap">Ngày tạo</th>
                  <th className="px-6 py-4 font-semibold uppercase whitespace-nowrap">Số lượng</th>
                  <th className="px-6 py-4 font-semibold uppercase whitespace-nowrap text-right">Thao tác</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-100 text-sm font-sans">
                {transfers.length === 0 ? (
                  <tr>
                    <td colSpan="6" className="text-center py-10 text-gray-500">
                      Chưa có phiếu luân chuyển nào.
                    </td>
                  </tr>
                ) : (
                  transfers.map((t) => {
                    const userWarehouseId = user?.branch?.warehouse?.id;
                    const isSource = t.sourceWarehouse?.id === userWarehouseId;
                    const isDestination = t.destinationWarehouse?.id === userWarehouseId;
                    
                    const canApprove = t.status === 'PENDING' && (isSource || (isAdmin && !isDestination));
                    const canShip = t.status === 'APPROVED' && (isSource || (isAdmin && !isDestination));
                    const canConfirm = t.status === 'IN_TRANSIT' && (isDestination || (isAdmin && !isSource));
                    const canCancel = ['PENDING', 'APPROVED'].includes(t.status)
                      && (isSource || isDestination || isAdmin);
  
                    return (
                      <tr key={t.id} className="hover:bg-slate-50/80 transition-colors">
                        <td className="px-6 py-4 font-medium text-primary whitespace-nowrap">{t.id}</td>
                        <td className="px-6 py-4">
                          <div className="flex flex-col gap-1">
                            <span className="text-gray-700 font-medium leading-tight">{t.sourceWarehouse?.name}</span>
                            <div className="flex items-start gap-1.5">
                              <ArrowRight size={13} className="text-gray-400 mt-0.5 shrink-0" />
                              <span className="text-primary font-bold leading-tight">{t.destinationWarehouse?.name}</span>
                            </div>
                          </div>
                        </td>
                        <td className="px-6 py-4 whitespace-nowrap">
                          {renderStatus(t.status)}
                        </td>
                        <td className="px-6 py-4 text-gray-500 whitespace-nowrap">
                          {new Date(t.createdAt).toLocaleDateString('vi-VN')}
                        </td>
                        <td className="px-6 py-4 text-gray-500 whitespace-nowrap">
                          <span className="inline-block px-2 py-1 bg-gray-100 rounded text-xs font-medium">
                            {t.details?.length || 0} Sản phẩm
                          </span>
                        </td>
                        <td className="px-6 py-4 text-right whitespace-nowrap">
                          <div className="flex gap-2 items-center justify-end">
                            <button
                              onClick={() => {
                                openDetail(t);
                              }}
                              className="p-1.5 bg-blue-50 text-blue-600 hover:bg-blue-100 rounded-lg transition-colors"
                              title="Xem chi tiết"
                            >
                              <Eye size={18} />
                            </button>
                            {canApprove && (
                              <button
                                onClick={() => handleApprove(t.id)}
                                disabled={submittingId === t.id}
                                className="inline-flex items-center px-3 py-1.5 bg-indigo-600 text-white hover:bg-opacity-90 rounded-lg text-xs font-medium transition-colors disabled:opacity-50"
                              >
                                {submittingId === t.id ? <Loader2 size={14} className="animate-spin mr-1" /> : <CheckCircle size={14} className="mr-1" />}
                                Duyệt phiếu
                              </button>
                            )}
                            {canShip && (
                              <button
                                onClick={() => handleShip(t.id)}
                                disabled={submittingId === t.id}
                                className="inline-flex items-center px-3 py-1.5 bg-blue-600 text-white hover:bg-opacity-90 rounded-lg text-xs font-medium transition-colors disabled:opacity-50"
                              >
                                {submittingId === t.id ? <Loader2 size={14} className="animate-spin mr-1" /> : <ArrowRight size={14} className="mr-1" />}
                                Giao hàng
                              </button>
                            )}
                            {canConfirm && (
                              <button
                                onClick={() => handleConfirm(t.id)}
                                disabled={submittingId === t.id}
                                className="inline-flex items-center px-3 py-1.5 bg-primary text-white hover:bg-opacity-90 rounded-lg text-xs font-medium transition-colors disabled:opacity-50"
                              >
                                {submittingId === t.id ? <Loader2 size={14} className="animate-spin mr-1" /> : <CheckCircle size={14} className="mr-1" />}
                                Đã nhận
                              </button>
                            )}
                            {canCancel && (
                              <button
                                onClick={() => handleCancel(t.id)}
                                disabled={submittingId === t.id}
                                className="inline-flex items-center px-3 py-1.5 bg-white border border-red-200 text-red-600 hover:bg-red-50 rounded-lg text-xs font-medium transition-colors disabled:opacity-50"
                              >
                                {submittingId === t.id ? <Loader2 size={14} className="animate-spin mr-1" /> : <XCircle size={14} className="mr-1" />}
                                Hủy phiếu
                              </button>
                            )}
                          </div>
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        )}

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

      <Modal
        isOpen={isDetailModalOpen}
        onClose={() => setIsDetailModalOpen(false)}
        title={`Chi tiết Phiếu luân chuyển ${selectedTransfer?.id || ''}`}
        size="lg"
      >
        <div className="py-2">
          {selectedTransfer?.details && selectedTransfer.details.length > 0 ? (
            <div className="overflow-x-auto border border-gray-200 rounded-lg">
              <table className="w-full text-left text-sm">
                <thead className="bg-gray-50 border-b border-gray-200">
                  <tr>
                    <th className="px-4 py-3 font-semibold text-gray-600">Sản phẩm</th>
                    <th className="px-4 py-3 font-semibold text-gray-600">SKU</th>
                    <th className="px-4 py-3 font-semibold text-gray-600">Serial Number</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-gray-100">
                  {selectedTransfer.details.map((detail, idx) => (
                    <tr key={idx} className="hover:bg-gray-50">
                      <td className="px-4 py-3">{detail.serial?.variant?.product?.name || '---'}</td>
                      <td className="px-4 py-3 text-gray-600">{detail.serial?.variant?.sku || '---'}</td>
                      <td className="px-4 py-3 font-medium text-primary">{detail.serial?.serialNumber}</td>
                    </tr>
                  ))}
                </tbody>
              </table>
            </div>
          ) : (
            <p className="text-gray-500 text-center py-4">Không có sản phẩm nào trong phiếu này.</p>
          )}
        </div>
      </Modal>

      <TransferFilterSidebar
        isOpen={showFilter}
        onClose={() => setShowFilter(false)}
        filters={filters}
        setFilters={setFilters}
        clearFilters={clearFilters}
        setPage={setPage}
      />

      {/* Modal xác nhận các bước xử lý phiếu luân chuyển */}
      <ConfirmModal {...confirmDialogProps} />
    </div>
  );
};

export default TransferList;
