import { useEffect, useState } from 'react';
import {
  Bar,
  BarChart,
  CartesianGrid,
  Legend,
  ResponsiveContainer,
  Tooltip,
  XAxis,
  YAxis,
} from 'recharts';
import { CircleDollarSign, PackageCheck, RotateCcw } from 'lucide-react';
import { toast } from 'react-hot-toast';
import StatisticService from '../../../services/StatisticService';
import { formatCurrency } from '../../../utils/formatters';
import ProductPerformanceTable from './components/ProductPerformanceTable';
import LowStockAlertWidget from './components/LowStockAlertWidget';
import InventoryAlertService from '../../../services/InventoryAlertService';

const EMPTY_METRICS = {
  totalRevenue: 0,
  totalSoldItems: 0,
  totalReturnedOrders: 0,
  topProducts: [],
  topCustomers: [],
};

function KpiCard({ title, value, description, icon: Icon, accentClass }) {
  return (
    <article className={`rounded-luxury border-l-4 bg-white p-5 shadow-card ${accentClass}`}>
      <div className="flex items-start justify-between gap-3">
        <div>
          <h3 className="text-sm font-medium text-gray-500">{title}</h3>
          <p className="mt-2 text-2xl font-bold text-gray-800">{value}</p>
          {description && <p className="mt-2 text-xs text-gray-500">{description}</p>}
        </div>
        <span className="rounded-xl bg-slate-50 p-3 text-primary"><Icon size={22} /></span>
      </div>
    </article>
  );
}

export default function AdminDashboard() {
  const [metrics, setMetrics] = useState(EMPTY_METRICS);
  const [productPerformance, setProductPerformance] = useState([]);
  const [lowStockAlerts, setLowStockAlerts] = useState([]);
  const [lowStockTotal, setLowStockTotal] = useState(0);
  const [loading, setLoading] = useState(false);
  const [filterType, setFilterType] = useState('all');

  useEffect(() => {
    const fetchDashboardData = async () => {
      try {
        setLoading(true);
        let start = '';
        let end = '';
        const now = new Date();

        if (filterType === 'today') {
          const startOfDay = new Date(now);
          const endOfDay = new Date(now);
          startOfDay.setHours(0, 0, 0, 0);
          endOfDay.setHours(23, 59, 59, 999);
          start = startOfDay.toISOString();
          end = endOfDay.toISOString();
        } else if (filterType === 'this_month') {
          start = new Date(now.getFullYear(), now.getMonth(), 1).toISOString();
          end = now.toISOString();
        } else if (filterType === 'this_year') {
          start = new Date(now.getFullYear(), 0, 1).toISOString();
          end = now.toISOString();
        }

        const branchId = 'default';
        const [dashboardResponse, productResponse, lowStockResponse] = await Promise.all([
          StatisticService.getDashboardMetrics(start, end, branchId),
          StatisticService.getProductPerformance(start, end, branchId),
          InventoryAlertService.getLowStockAlerts(0, 8).catch((error) => {
            console.error('Không thể tải cảnh báo tồn kho:', error);
            return null;
          }),
        ]);

        setMetrics(dashboardResponse?.data ?? EMPTY_METRICS);
        setProductPerformance(productResponse?.data ?? []);
        setLowStockAlerts(lowStockResponse?.data?.data ?? []);
        setLowStockTotal(lowStockResponse?.data?.totalElements ?? 0);
      } catch (error) {
        console.error('Lỗi tải dashboard:', error);
        toast.error(error.response?.data?.message || 'Không thể tải dữ liệu thống kê.');
      } finally {
        setLoading(false);
      }
    };

    fetchDashboardData();
  }, [filterType]);

  return (
    <main className="min-h-screen bg-gray-50 p-6">
      <div className="mb-6 flex flex-col gap-4 sm:flex-row sm:items-center sm:justify-between">
        <div>
          <h1 className="text-3xl font-bold text-primary">Thống kê tổng quan</h1>
          <p className="mt-1 text-sm text-gray-500">Theo dõi doanh thu, giá vốn và hiệu quả kinh doanh.</p>
        </div>
        <div className="flex items-center space-x-3 rounded-luxury border border-gray-100 bg-white px-4 py-2 shadow-sm">
          <span className="hidden text-sm font-medium text-gray-500 sm:inline-block">Thời gian:</span>
          <select
            className="cursor-pointer border-none bg-transparent text-sm font-semibold text-primary outline-none focus:ring-0"
            value={filterType}
            onChange={(event) => setFilterType(event.target.value)}
          >
            <option value="all">Toàn thời gian</option>
            <option value="today">Hôm nay</option>
            <option value="this_month">Tháng này</option>
            <option value="this_year">Năm nay</option>
          </select>
        </div>
      </div>

      {loading ? (
        <div className="flex h-64 items-center justify-center">
          <div className="h-12 w-12 animate-spin rounded-full border-b-2 border-primary" />
        </div>
      ) : (
        <>
          <section className="mb-8 grid grid-cols-1 gap-5 md:grid-cols-3">
            <KpiCard
              title="Doanh thu đã giao"
              value={formatCurrency(metrics.totalRevenue)}
              description="Theo bộ lọc thời gian đang chọn"
              icon={CircleDollarSign}
              accentClass="border-green-500"
            />
            <KpiCard
              title="Hàng đã bán"
              value={`${Number(metrics.totalSoldItems || 0).toLocaleString('vi-VN')} sản phẩm`}
              description="Số lượng thuộc đơn đã giao"
              icon={PackageCheck}
              accentClass="border-indigo-500"
            />
            <KpiCard
              title="Đơn bị hủy"
              value={`${Number(metrics.totalReturnedOrders || 0).toLocaleString('vi-VN')} đơn hàng`}
              description="Theo bộ lọc thời gian đang chọn"
              icon={RotateCcw}
              accentClass="border-red-500"
            />
          </section>

          <section className="mb-8 grid grid-cols-1 gap-8 lg:grid-cols-2">
            <div className="rounded-luxury bg-white p-6 shadow-card">
              <h2 className="mb-4 text-xl font-bold text-gray-800">Top 10 hàng bán chạy</h2>
              <div className="h-80">
                <ResponsiveContainer width="100%" height="100%">
                  <BarChart data={metrics.topProducts || []} layout="vertical" margin={{ top: 20, right: 30, left: 20, bottom: 5 }}>
                    <CartesianGrid strokeDasharray="3 3" />
                    <XAxis type="number" />
                    <YAxis dataKey="sku" type="category" width={120} />
                    <Tooltip formatter={(value) => [`${value} sản phẩm`, 'Đã bán']} />
                    <Legend />
                    <Bar dataKey="totalQuantitySold" name="Số lượng bán" fill="#8b7355" radius={[0, 4, 4, 0]} />
                  </BarChart>
                </ResponsiveContainer>
              </div>
            </div>

            <div className="overflow-hidden rounded-luxury bg-white p-6 shadow-card">
              <h2 className="mb-4 text-xl font-bold text-gray-800">Top 10 khách mua nhiều nhất</h2>
              <div className="overflow-x-auto">
                <table className="min-w-full divide-y divide-gray-200">
                  <thead className="bg-gray-50">
                    <tr>
                      <th className="px-5 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">Khách hàng</th>
                      <th className="px-5 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">Số đơn</th>
                      <th className="px-5 py-3 text-left text-xs font-medium uppercase tracking-wider text-gray-500">Tổng chi tiêu</th>
                    </tr>
                  </thead>
                  <tbody className="divide-y divide-gray-200 bg-white">
                    {(metrics.topCustomers || []).map((customer, index) => (
                      <tr key={customer.userId || index} className="hover:bg-gray-50">
                        <td className="whitespace-nowrap px-5 py-4">
                          <div className="text-sm font-medium text-gray-900">{customer.fullName}</div>
                          <div className="text-sm text-gray-500">{customer.phoneNumber || customer.email}</div>
                        </td>
                        <td className="whitespace-nowrap px-5 py-4 text-sm text-gray-500">{customer.totalOrders}</td>
                        <td className="whitespace-nowrap px-5 py-4 text-sm font-bold text-primary">{formatCurrency(customer.totalSpent)}</td>
                      </tr>
                    ))}
                    {(metrics.topCustomers || []).length === 0 && (
                      <tr><td colSpan="3" className="px-6 py-8 text-center text-sm text-gray-500">Chưa có dữ liệu.</td></tr>
                    )}
                  </tbody>
                </table>
              </div>
            </div>
          </section>

          <LowStockAlertWidget alerts={lowStockAlerts} totalElements={lowStockTotal} />

          <ProductPerformanceTable products={productPerformance} />
        </>
      )}
    </main>
  );
}
