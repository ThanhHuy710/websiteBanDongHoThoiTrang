import { Plus, Eye } from 'lucide-react';
import Button from '../../../components/ui/Button';
import ImportTicketForm from './components/ImportTicketForm';
import ImportTicketDetail from './components/ImportTicketDetail';
import Pagination from '../../../components/ui/Pagination';
import useImportTicketManagement from './hooks/useImportTicketManagement';

//phiếu nhập kho, quản lý danh sách phiếu nhập kho, tạo phiếu nhập kho mới, xem chi tiết phiếu nhập kho
const ImportTicketList = () => {
  // Lấy dữ liệu và handler từ hook quản lý phiếu nhập kho.
  const {
    tickets, loading, currentPage, setCurrentPage, pageSize, setPageSize, totalPages, totalElements,
    view, selectedTicket, handleCreateNew, handleViewDetail, handleBackToList,
  } = useImportTicketManagement();

  const formatCurrency = (amount) => {
    return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(amount);
  };

  const formatDate = (dateString) => {
    if (!dateString) return '---';
    return new Date(dateString).toLocaleString('vi-VN');
  };

  if (view === 'create') {
    return <ImportTicketForm onBack={handleBackToList} />;
  }

  if (view === 'detail' && selectedTicket) {
    return <ImportTicketDetail ticketId={selectedTicket.id} onBack={handleBackToList} />;
  }

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex justify-between items-center">
          <h1 className="text-3xl font-bold text-primary">Quản lý Phiếu Nhập Kho</h1>
          <Button onClick={handleCreateNew} className="flex items-center gap-2">
            <Plus size={20} />
            Lập Phiếu Nhập
          </Button>
        </div>
      </div>
      
      <div className="flex flex-1 flex-col overflow-hidden rounded-xl border border-slate-200 bg-white shadow-sm">
        <div className="flex-1 overflow-auto">
          <table className="w-full min-w-[1000px] text-left border-collapse">
            <thead>
              <tr className="bg-slate-50 border-b border-gray-200">
                <th className="p-4 font-semibold text-primary">Mã Phiếu (ID)</th>
                <th className="p-4 font-semibold text-primary">Ngày Nhập</th>
                <th className="p-4 font-semibold text-primary">Người Lập</th>
                <th className="p-4 font-semibold text-primary">Tổng Tiền</th>
                <th className="p-4 font-semibold text-primary">Ghi Chú</th>
                <th className="p-4 font-semibold text-primary text-center">Thao Tác</th>
              </tr>
            </thead>
            <tbody>
              {loading ? (
                <tr>
                  <td colSpan="5" className="p-8 text-center text-gray-500">Đang tải dữ liệu...</td>
                </tr>
              ) : tickets.length === 0 ? (
                <tr>
                  <td colSpan="6" className="p-8 text-center text-gray-500">Chưa có phiếu nhập kho nào.</td>
                </tr>
              ) : (
                tickets.map((item) => (
                  <tr key={item.id} className="border-b border-gray-100 hover:bg-slate-50 transition-colors">
                    <td className="p-4 font-medium text-primary text-sm truncate max-w-[150px]" title={item.id}>
                      {item.id}
                    </td>
                    <td className="p-4 text-gray-600">{formatDate(item.importDate)}</td>
                    <td className="p-4 text-gray-600">{item.admin?.fullName || item.admin?.username || item.admin?.id}</td>
                    <td className="p-4 text-danger font-semibold">{formatCurrency(item.totalAmount)}</td>
                    <td className="p-4 text-gray-600 truncate max-w-[200px]">{item.note || '---'}</td>
                    <td className="p-4 text-center">
                      <button
                        onClick={() => handleViewDetail(item)}
                        className="p-2 text-blue-600 hover:bg-blue-50 rounded-full transition-colors"
                        title="Xem chi tiết"
                      >
                        <Eye size={20} />
                      </button>
                    </td>
                  </tr>
                ))
              )}
            </tbody>
          </table>
        </div>

        {/* Pagination */}
        <div className="shrink-0 p-4 border-t border-slate-200 bg-white">
          <Pagination
            currentPage={currentPage}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={pageSize}
            onChangePage={setCurrentPage}
            onChangeLimit={setPageSize}
          />
        </div>
      </div>
    </div>
  );
};

export default ImportTicketList;
