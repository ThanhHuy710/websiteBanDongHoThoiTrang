import { useCallback, useRef, useState } from 'react';

const DEFAULT_OPTIONS = {
  title: 'Nhập lý do',
  label: 'Lý do',
  placeholder: 'Nhập lý do...',
  confirmText: 'Xác nhận',
  cancelText: 'Hủy',
  variant: 'danger',
  required: true,
};

// Hook điều phối ReasonModal và trả nội dung lý do về handler nghiệp vụ đang chờ.
export default function useReasonDialog() {
  // State lưu cấu hình modal; resolver giữ callback của lần nhập hiện tại.
  const [dialog, setDialog] = useState({ isOpen: false, ...DEFAULT_OPTIONS });
  const resolverRef = useRef(null);

  // Mở modal nhập lý do và chờ người dùng xác nhận hoặc hủy.
  const requestReason = useCallback((options = {}) => new Promise((resolve) => {
    resolverRef.current = resolve;
    setDialog({ isOpen: true, ...DEFAULT_OPTIONS, ...options });
  }), []);

  // Đóng modal và trả lý do đã nhập về handler gọi ban đầu.
  const finish = useCallback((reason) => {
    setDialog((current) => ({ ...current, isOpen: false }));
    resolverRef.current?.(reason);
    resolverRef.current = null;
  }, []);

  return {
    requestReason,
    reasonDialogProps: {
      ...dialog,
      onConfirm: (reason) => finish(reason),
      onClose: () => finish(null),
    },
  };
}
