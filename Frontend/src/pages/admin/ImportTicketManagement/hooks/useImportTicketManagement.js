import { useCallback, useEffect, useState } from 'react';
import { useSearchParams } from 'react-router-dom';
import { toast } from 'react-hot-toast';
import ImportTicketService from '../../../../services/ImportTicketService';

// Hook xử lý module Phiếu nhập kho: tải danh sách, phân trang và chuyển chế độ xem.
export default function useImportTicketManagement() {
  // State lưu danh sách phiếu nhập và trạng thái tải.
  const [tickets, setTickets] = useState([]);
  const [loading, setLoading] = useState(true);
  const [searchParams, setSearchParams] = useSearchParams();
  const currentPage = parseInt(searchParams.get('page') || '0', 10);
  const pageSize = parseInt(searchParams.get('limit') || '10', 10);
  const [totalPages, setTotalPages] = useState(0);
  const [totalElements, setTotalElements] = useState(0);

  // State quản lý màn danh sách, tạo mới hoặc xem chi tiết.
  const [view, setView] = useState('list');
  const [selectedTicket, setSelectedTicket] = useState(null);

  const setCurrentPage = (newPage) => setSearchParams((current) => { current.set('page', newPage); return current; });
  const setPageSize = (newLimit) => setSearchParams((current) => { current.set('limit', newLimit); current.set('page', 0); return current; });

  // Tải danh sách phiếu nhập theo trang hiện tại.
  const fetchTickets = useCallback(async () => {
    try {
      setLoading(true);
      const response = await ImportTicketService.getAll(currentPage, pageSize);
      const pageResult = response?.data || response;
      setTickets(pageResult.data || []);
      setTotalPages(pageResult.totalPages || 0);
      setTotalElements(pageResult.totalElements || 0);
    } catch { toast.error('Lỗi khi tải danh sách phiếu nhập'); }
    finally { setLoading(false); }
  }, [currentPage, pageSize]);

  // Chỉ tải danh sách khi module đang ở chế độ list.
  useEffect(() => {
    // eslint-disable-next-line react-hooks/set-state-in-effect
    if (view === 'list') fetchTickets();
  }, [fetchTickets, view]);

  const handleCreateNew = () => setView('create');
  const handleViewDetail = (ticket) => { setSelectedTicket(ticket); setView('detail'); };
  const handleBackToList = () => { setView('list'); setSelectedTicket(null); };

  return {
    // Dữ liệu và phân trang
    tickets, loading, currentPage, setCurrentPage, pageSize, setPageSize, totalPages, totalElements,
    // Chế độ hiển thị và thao tác
    view, selectedTicket, handleCreateNew, handleViewDetail, handleBackToList,
  };
}
