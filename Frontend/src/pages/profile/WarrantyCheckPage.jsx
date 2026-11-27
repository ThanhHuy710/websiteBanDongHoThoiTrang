import { useState, useEffect } from 'react';
import { toast } from 'react-hot-toast';
import { Search, Clock, ShieldCheck, CheckCircle, XCircle } from 'lucide-react';
import ElectronicWarrantyService from '../../services/ElectronicWarrantyService';
import { useAuth } from '../../contexts/AuthContext';
import LoadingSpinner from '../../components/ui/LoadingSpinner';
import Button from '../../components/ui/Button';

export default function WarrantyCheckPage() {
  const { user } = useAuth();
  const [warranties, setWarranties] = useState([]);
  const [loading, setLoading] = useState(true);
  const [search, setSearch] = useState('');
  const [page, setPage] = useState(0);
  const [totalPages, setTotalPages] = useState(1);

  useEffect(() => {
    if (user?.id) {
      // Reload when the authenticated user or page changes.
      // eslint-disable-next-line react-hooks/immutability
      fetchWarranties();
    }
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [user?.id, page]);

  const fetchWarranties = async () => {
    try {
      setLoading(true);
      const res = await ElectronicWarrantyService.getByUserId(user.id, page, 10, search);
      if (res?.data) {
        setWarranties(res.data.data || []);
        setTotalPages(res.data.totalPages || 1);
      }
    } catch (error) {
      console.error(error);
      toast.error('Lỗi khi tải thông tin bảo hành');
    } finally {
      setLoading(false);
    }
  };

  const handleSearch = (e) => {
    e.preventDefault();
    setPage(0);
    fetchWarranties();
  };

  const calculateDaysLeft = (expirationDate) => {
    const end = new Date(expirationDate);
    const now = new Date();
    const diff = end - now;
    const days = Math.ceil(diff / (1000 * 60 * 60 * 24));
    return days > 0 ? days : 0;
  };

  return (
    <div className="container mx-auto px-4 py-8 max-w-6xl">
      <div className="bg-white rounded-luxury shadow-card p-6 md:p-8 min-h-[70vh]">
        <div className="flex flex-col md:flex-row justify-between items-start md:items-center mb-8 gap-4 border-b border-gray-100 pb-6">
          <div>
            <h1 className="text-2xl  font-bold text-primary flex items-center gap-2">
              <ShieldCheck className="text-secondary" size={28} />
              Tra Cứu Bảo Hành Điện Tử
            </h1>
            <p className="text-sm text-gray-500 font-sans mt-1">Quản lý và tra cứu thời hạn bảo hành các sản phẩm của bạn</p>
          </div>

          <form onSubmit={handleSearch} className="flex w-full md:w-auto relative">
            <input
              type="text"
              placeholder="Tên sản phẩm hoặc mã Serial..."
              value={search}
              onChange={(e) => setSearch(e.target.value)}
              className="w-full md:w-80 pl-4 pr-12 py-2.5 rounded-l-luxury border border-gray-200 focus:outline-none focus:ring-1 focus:ring-primary focus:border-primary text-sm font-sans"
            />
            <button
              type="submit"
              className="bg-primary text-white px-4 py-2.5 rounded-r-luxury hover:bg-primary-dark transition-colors flex items-center justify-center"
            >
              <Search size={18} />
            </button>
          </form>
        </div>

        {loading ? (
          <div className="flex justify-center items-center py-20">
            <LoadingSpinner />
          </div>
        ) : warranties.length > 0 ? (
          <div className="grid grid-cols-1 xl:grid-cols-2 gap-6">
            {warranties.map((warranty) => {
              const daysLeft = calculateDaysLeft(warranty.expirationDate);
              const isActive = daysLeft > 0;

              return (
                <div key={warranty.id} className="border border-gray-100 rounded-luxury p-5 hover:shadow-md transition-shadow relative overflow-hidden group">
                  <div className={`absolute top-0 right-0 w-2 h-full ${isActive ? 'bg-green-500' : 'bg-red-500'}`}></div>

                  <div className="flex gap-4">
                    <div className="w-24 h-24 rounded-lg overflow-hidden flex-shrink-0 bg-gray-50 border border-gray-100 flex items-center justify-center">
                      {warranty.serial?.variant?.imageUrl ? (
                        <img src={warranty.serial?.variant?.imageUrl} alt={warranty.serial?.variant?.product?.name} className="w-full h-full object-contain group-hover:scale-105 transition-transform duration-500" />
                      ) : (
                        <ShieldCheck size={32} className="text-gray-300" />
                      )}
                    </div>

                    <div className="flex-1 min-w-0">
                      <h3 className="font-bold text-gray-800 text-base leading-tight mb-1 truncate" title={warranty.serial?.variant?.product?.name}>
                        {warranty.serial?.variant?.product?.name || 'Sản phẩm không xác định'}
                      </h3>
                      <p className="text-xs text-gray-500 mb-3 truncate">Mã SKU: <span className="font-medium text-gray-700">{warranty.serial?.variant?.sku}</span></p>

                      <div className="space-y-1.5 text-sm">
                        <div className="flex justify-between items-center">
                          <span className="text-gray-500 text-xs">Mã Serial:</span>
                          <span className="font-mono font-medium text-primary text-xs bg-primary/5 px-2 py-0.5 rounded">{warranty.serial?.serialNumber}</span>
                        </div>
                        <div className="flex justify-between items-center">
                          <span className="text-gray-500 text-xs">Kích hoạt:</span>
                          <span className="text-gray-800 text-xs">{new Date(warranty.activationDate).toLocaleDateString('vi-VN')}</span>
                        </div>
                        <div className="flex justify-between items-center">
                          <span className="text-gray-500 text-xs">Hết hạn:</span>
                          <span className={`text-xs font-semibold ${isActive ? 'text-green-600' : 'text-danger'}`}>
                            {new Date(warranty.expirationDate).toLocaleDateString('vi-VN')}
                          </span>
                        </div>
                      </div>
                    </div>
                  </div>

                  <div className="mt-4 pt-4 border-t border-gray-50 flex items-center justify-between">
                    <div className="flex items-center gap-1.5">
                      {isActive ? (
                        <>
                          <CheckCircle className="text-green-500" size={16} />
                          <span className="text-xs font-medium text-green-600">Còn hiệu lực</span>
                        </>
                      ) : (
                        <>
                          <XCircle className="text-red-500" size={16} />
                          <span className="text-xs font-medium text-red-600">Đã hết hạn</span>
                        </>
                      )}
                    </div>
                    {isActive && (
                      <span className="text-xs text-gray-500 flex items-center gap-1">
                        <Clock size={14} /> Còn {daysLeft} ngày
                      </span>
                    )}
                  </div>
                </div>
              );
            })}
          </div>
        ) : (
          <div className="text-center py-16 px-4">
            <div className="mx-auto w-20 h-20 bg-gray-50 rounded-full flex items-center justify-center mb-4 border border-gray-100">
              <ShieldCheck className="text-gray-300" size={40} />
            </div>
            <h3 className="text-lg font-bold text-gray-800 mb-2">Không tìm thấy bảo hành</h3>
            <p className="text-gray-500 text-sm max-w-md mx-auto">
              {search
                ? `Không có thẻ bảo hành nào phù hợp với từ khóa "${search}"`
                : "Bạn chưa có sản phẩm nào được kích hoạt bảo hành điện tử trong hệ thống."}
            </p>
            {search && (
              <Button
                variant="outline"
                className="mt-6 text-sm"
                onClick={() => { setSearch(''); setPage(0); fetchWarranties(); }}
              >
                Xóa tìm kiếm
              </Button>
            )}
          </div>
        )}

        {totalPages > 1 && (
          <div className="flex items-center justify-center gap-2 mt-8 pt-6 border-t border-gray-100">
            <button
              onClick={() => setPage((p) => Math.max(0, p - 1))}
              disabled={page === 0}
              className="px-3 py-1.5 text-sm border border-gray-200 rounded-luxury disabled:opacity-50 hover:bg-gray-50 transition-colors font-medium text-gray-700"
            >
              Trang trước
            </button>
            <span className="text-sm text-gray-600 font-medium">
              Trang {page + 1} / {totalPages}
            </span>
            <button
              onClick={() => setPage((p) => Math.min(totalPages - 1, p + 1))}
              disabled={page >= totalPages - 1}
              className="px-3 py-1.5 text-sm border border-gray-200 rounded-luxury disabled:opacity-50 hover:bg-gray-50 transition-colors font-medium text-gray-700"
            >
              Trang sau
            </button>
          </div>
        )}
      </div>
    </div>
  );
}
