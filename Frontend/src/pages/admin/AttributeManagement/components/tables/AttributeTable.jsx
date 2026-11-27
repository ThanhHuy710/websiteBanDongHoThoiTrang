import { Edit, Trash2 } from 'lucide-react';
import LoadingSpinner from '../../../../../components/ui/LoadingSpinner';

export default function AttributeTable({ items, loading, onEdit, onDelete }) {
  if (loading) {
    return (
      <div className="flex-1 flex justify-center items-center py-20">
        <LoadingSpinner />
      </div>
    );
  }

  return (
    <div className="overflow-auto flex-1 custom-scrollbar">
      <table className="w-full text-left border-collapse min-w-[600px]">
        <thead className="sticky top-0 bg-slate-50 z-10 shadow-sm">
          <tr className="bg-slate-50 text-sm text-gray-600 font-sans border-b border-gray-200">
            <th className="py-4 px-5 font-semibold w-64">ID</th>
            <th className="py-4 px-5 font-semibold">Tên</th>
            <th className="py-4 px-5 font-semibold text-center w-32">Thao tác</th>
          </tr>
        </thead>
        <tbody className="text-sm font-sans divide-y divide-gray-100">
          {items.length > 0 ? items.map((item) => (
            <tr key={item.id} className="hover:bg-slate-50/80 transition-colors">
              <td className="py-3 px-5 text-gray-500">{item.id}</td>
              <td className="py-3 px-5">
                <span className=" font-bold text-primary">{item.name}</span>
              </td>
              <td className="py-3 px-5 text-center">
                <div className="flex justify-center items-center gap-2">
                  <button
                    onClick={() => onEdit(item)}
                    className="p-1.5 text-blue-600 hover:bg-blue-50 rounded-lg transition-colors"
                    title="Sửa"
                  >
                    <Edit size={16} />
                  </button>
                  <button
                    onClick={() => onDelete(item.id)}
                    className="p-1.5 text-danger hover:bg-red-50 rounded-lg transition-colors"
                    title="Xóa/Ẩn"
                  >
                    <Trash2 size={16} />
                  </button>
                </div>
              </td>
            </tr>
          )) : (
            <tr>
              <td colSpan="3" className="py-16 text-center text-gray-400">
                Không tìm thấy dữ liệu nào
              </td>
            </tr>
          )}
        </tbody>
      </table>
    </div>
  );
}
