import { useState, useEffect } from 'react';
import { ArrowLeft, Trash2, Plus, Upload } from 'lucide-react';
import { toast } from 'react-hot-toast';
import Button from '../../../../components/ui/Button';
import Input from '../../../../components/ui/Input';
import SupplierService from '../../../../services/SupplierService';
import WarehouseService from '../../../../services/WarehouseService';
import ProductService from '../../../../services/ProductService';
import ImportTicketService from '../../../../services/ImportTicketService';
import { useAuth } from '../../../../contexts/AuthContext';

const ImportTicketForm = ({ onBack }) => {
  const { user } = useAuth();
  const [suppliers, setSuppliers] = useState([]);
  const [warehouses, setWarehouses] = useState([]);
  const [products, setProducts] = useState([]); // Chứa danh sách SP để chọn

  const [selectedSupplier, setSelectedSupplier] = useState('');
  const [selectedWarehouse, setSelectedWarehouse] = useState('');
  const [note, setNote] = useState('');

  const [details, setDetails] = useState([]);
  const [isSubmitting, setIsSubmitting] = useState(false);

  useEffect(() => {
    const fetchDropdownData = async () => {
      try {
        const supRes = await SupplierService.getAllSuppliers(0, 100);
        const warRes = await WarehouseService.getAllWarehouses();
        const prodRes = await ProductService.getAll(0, 100); // Lấy sp để build dropdown

        setSuppliers(supRes?.data?.data || supRes?.data || []);
        setWarehouses(warRes?.data || []);
        setProducts(prodRes?.data?.data || prodRes?.data || []);
      } catch {
        toast.error('Lỗi khi tải dữ liệu phụ trợ');
      }
    };
    fetchDropdownData();
  }, []);

  const handleAddDetail = () => {
    setDetails([...details, { productId: '', variantId: '', quantity: 1, unitPrice: 0 }]);
  };

  const handleUploadExcel = async (e) => {
    const file = e.target.files[0];
    if (!file) return;

    const formData = new FormData();
    formData.append('file', file);

    try {
      toast.loading('Đang xử lý file...', { id: 'uploadExcel' });
      const response = await ImportTicketService.previewExcel(formData);
      
      const { validDetails, errors } = response.data;
      
      if (validDetails && validDetails.length > 0) {
        // Ánh xạ data trả về sang định dạng details hiện tại
        const newDetails = validDetails.map(d => ({
          productId: d.productId,
          variantId: d.variantId,
          quantity: d.quantity,
          unitPrice: d.unitPrice
        }));
        
        setDetails(prev => [...prev, ...newDetails]);
        toast.success(`Đã thêm ${validDetails.length} sản phẩm từ file`, { id: 'uploadExcel' });
      } else {
        toast.dismiss('uploadExcel');
      }

      if (errors && errors.length > 0) {
        errors.forEach(err => toast.error(err, { duration: 5000 }));
      }
    } catch (error) {
      toast.error(error?.response?.data?.message || 'Lỗi khi đọc file Excel', { id: 'uploadExcel' });
    }
    
    // Xóa file đã chọn để có thể chọn lại file cũ nếu sửa
    e.target.value = null;
  };

  const handleRemoveDetail = (index) => {
    const newDetails = [...details];
    newDetails.splice(index, 1);
    setDetails(newDetails);
  };

  const handleDetailChange = (index, field, value) => {
    const newDetails = [...details];
    newDetails[index][field] = value;

    // Reset variant if product changes
    if (field === 'productId') {
      newDetails[index].variantId = '';
    }

    setDetails(newDetails);
  };

  const calculateTotal = () => {
    return details.reduce((acc, curr) => acc + (curr.quantity * curr.unitPrice), 0);
  };

  // VALIDATE FORM: Kiểm tra nhà cung cấp, kho và chi tiết sản phẩm trước khi tạo phiếu nhập.
  const handleSubmit = async (e) => {
    e.preventDefault();
    if (!selectedSupplier || !selectedWarehouse) {
      toast.error('Vui lòng chọn Nhà cung cấp và Kho nhận');
      return;
    }
    if (details.length === 0) {
      toast.error('Vui lòng thêm ít nhất 1 sản phẩm');
      return;
    }

    // VALIDATE FORM: Kiểm tra số lượng và giá nhập của từng chi tiết phiếu.
    for (let i = 0; i < details.length; i++) {
      if (!details[i].variantId) {
        toast.error(`Dòng ${i + 1}: Vui lòng chọn biến thể sản phẩm`);
        return;
      }
      if (details[i].quantity <= 0) {
        toast.error(`Dòng ${i + 1}: Số lượng phải > 0`);
        return;
      }
      if (details[i].unitPrice <= 0) {
        toast.error(`Dòng ${i + 1}: Đơn giá phải > 0`);
        return;
      }
    }

    setIsSubmitting(true);
    try {
      const payload = {
        supplierId: selectedSupplier,
        receivingWarehouseId: selectedWarehouse,
        adminId: user?.id,
        note: note,
        details: details.map(d => ({
          variantId: d.variantId,
          quantity: parseInt(d.quantity),
          unitPrice: parseFloat(d.unitPrice)
        }))
      };

      await ImportTicketService.create(payload);
      toast.success('Lập phiếu nhập thành công');
      onBack();
    } catch (error) {
      toast.error(error?.response?.data?.message || 'Lỗi khi lập phiếu nhập');
    } finally {
      setIsSubmitting(false);
    }
  };

  return (
    <div className="space-y-6">
      <div className="flex items-center gap-4">
        <button onClick={onBack} className="text-gray-500 hover:text-primary transition-colors">
          <ArrowLeft size={24} />
        </button>
        <h1 className="text-3xl  font-bold text-primary">Lập Phiếu Nhập Mới</h1>
      </div>

      <div className="bg-white rounded-luxury shadow-card p-6">
        <form onSubmit={handleSubmit} className="space-y-8">

          {/* Section 1: Thông tin chung */}
          <div>
            <h2 className="text-xl  font-bold text-primary border-b pb-2 mb-4">1. Thông tin chung</h2>
            <div className="grid grid-cols-1 md:grid-cols-2 gap-6">
              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Nhà cung cấp <span className="text-danger">*</span>
                </label>
                <select
                  className="w-full px-4 py-2 border border-gray-300 rounded-luxury focus:outline-none focus:ring-2 focus:ring-primary/20"
                  value={selectedSupplier}
                  onChange={(e) => setSelectedSupplier(e.target.value)}
                  required
                >
                  <option value="">-- Chọn Nhà cung cấp --</option>
                  {suppliers.map(s => (
                    <option key={s.id} value={s.id}>{s.name}</option>
                  ))}
                </select>
              </div>

              <div>
                <label className="block text-sm font-medium text-gray-700 mb-1">
                  Kho nhận hàng <span className="text-danger">*</span>
                </label>
                <select
                  className="w-full px-4 py-2 border border-gray-300 rounded-luxury focus:outline-none focus:ring-2 focus:ring-primary/20"
                  value={selectedWarehouse}
                  onChange={(e) => setSelectedWarehouse(e.target.value)}
                  required
                >
                  <option value="">-- Chọn Kho --</option>
                  {warehouses.map(w => (
                    <option key={w.id} value={w.id}>{w.name}</option>
                  ))}
                </select>
              </div>

              <div className="md:col-span-2">
                <label className="block text-sm font-medium text-gray-700 mb-1">Ghi chú phiếu nhập</label>
                <textarea
                  className="w-full px-4 py-2 border border-gray-300 rounded-luxury focus:outline-none focus:ring-2 focus:ring-primary/20"
                  rows="2"
                  value={note}
                  onChange={(e) => setNote(e.target.value)}
                  placeholder="Nhập lý do, hoặc mã vận đơn..."
                ></textarea>
              </div>
            </div>
          </div>

          {/* Section 2: Chi tiết sản phẩm */}
          <div>
            <div className="flex justify-between items-center border-b pb-2 mb-4">
              <h2 className="text-xl  font-bold text-primary">2. Chi tiết mặt hàng</h2>
              <div className="flex gap-2">
                <Button type="button" variant="outline" className="flex items-center gap-1 text-sm" onClick={() => document.getElementById('excel-upload').click()}>
                  <Upload size={16} /> Nhập từ Excel
                </Button>
                <input id="excel-upload" type="file" accept=".xlsx" className="hidden" onChange={handleUploadExcel} />
                <Button type="button" onClick={handleAddDetail} variant="outline" className="flex items-center gap-1 text-sm">
                  <Plus size={16} /> Thêm dòng
                </Button>
              </div>
            </div>

            <div className="overflow-x-auto">
              <table className="w-full text-left border-collapse">
                <thead>
                  <tr className="bg-slate-50 border-b border-gray-200">
                    <th className="p-3 font-semibold text-primary w-1/3">Sản phẩm</th>
                    <th className="p-3 font-semibold text-primary w-1/4">Biến thể (Màu/Dây)</th>
                    <th className="p-3 font-semibold text-primary w-1/6">Số lượng</th>
                    <th className="p-3 font-semibold text-primary w-1/6">Đơn giá nhập</th>
                    <th className="p-3 font-semibold text-primary text-center">Xóa</th>
                  </tr>
                </thead>
                <tbody>
                  {details.length === 0 ? (
                    <tr>
                      <td colSpan="5" className="p-6 text-center text-gray-500">Chưa có mặt hàng nào. Vui lòng bấm "Thêm dòng"</td>
                    </tr>
                  ) : details.map((detail, index) => {
                    const selectedProduct = products.find(p => p.id === detail.productId);
                    const variants = selectedProduct ? selectedProduct.variants : [];

                    return (
                      <tr key={index} className="border-b border-gray-100">
                        <td className="p-3">
                          <select
                            className="w-full px-3 py-2 border border-gray-300 rounded-luxury text-sm"
                            value={detail.productId}
                            onChange={(e) => handleDetailChange(index, 'productId', e.target.value)}
                          >
                            <option value="">-- Chọn Sản phẩm --</option>
                            {products.map(p => (
                              <option key={p.id} value={p.id}>{p.name}</option>
                            ))}
                          </select>
                        </td>
                        <td className="p-3">
                          <select
                            className="w-full px-3 py-2 border border-gray-300 rounded-luxury text-sm"
                            value={detail.variantId}
                            onChange={(e) => handleDetailChange(index, 'variantId', e.target.value)}
                            disabled={!detail.productId}
                          >
                            <option value="">-- Chọn Biến thể --</option>
                            {variants.map(v => (
                              <option key={v.id} value={v.id}>SKU: {v.sku} - {v.colorScheme} - {v.strapMaterial?.name}</option>
                            ))}
                          </select>
                        </td>
                        <td className="p-3">
                          <Input
                            type="number"
                            min="1"
                            value={detail.quantity}
                            onChange={(e) => handleDetailChange(index, 'quantity', e.target.value)}
                            className="w-full"
                          />
                        </td>
                        <td className="p-3">
                          <Input
                            type="number"
                            min="0"
                            step="1000"
                            value={detail.unitPrice}
                            onChange={(e) => handleDetailChange(index, 'unitPrice', e.target.value)}
                            className="w-full"
                          />
                        </td>
                        <td className="p-3 text-center">
                          <button type="button" onClick={() => handleRemoveDetail(index)} className="text-danger hover:text-red-800">
                            <Trash2 size={18} />
                          </button>
                        </td>
                      </tr>
                    );
                  })}
                </tbody>
              </table>
            </div>

            <div className="mt-4 flex justify-end items-center gap-4">
              <span className="text-lg font-medium text-gray-700">Tổng tiền thanh toán:</span>
              <span className="text-2xl  font-bold text-danger">
                {new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(calculateTotal())}
              </span>
            </div>
          </div>

          <div className="flex justify-end gap-3 pt-6 border-t border-gray-200">
            <Button type="button" variant="outline" onClick={onBack}>Hủy bỏ</Button>
            <Button type="submit" disabled={isSubmitting}>
              {isSubmitting ? 'Đang lưu...' : 'Hoàn Tất Lập Phiếu'}
            </Button>
          </div>
        </form>
      </div>
    </div>
  );
};

export default ImportTicketForm;
