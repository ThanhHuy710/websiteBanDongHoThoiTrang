import { useCallback, useRef, useState } from 'react';

const DEFAULT_OPTIONS = {
  title: 'Xác nhận thao tác',
  message: 'Bạn có chắc chắn muốn thực hiện thao tác này?',
  confirmText: 'Xác nhận',
  cancelText: 'Hủy',
  variant: 'primary',
};

// Hook điều phối ConfirmModal và trả kết quả xác nhận về đúng handler đang chờ.
export default function useConfirmDialog() {
  // State lưu nội dung modal; resolver giữ callback của lần xác nhận hiện tại.
  const [dialog, setDialog] = useState({ isOpen: false, ...DEFAULT_OPTIONS });
  const resolverRef = useRef(null);

  // Mở modal và trả Promise để handler nghiệp vụ tiếp tục sau lựa chọn của người dùng.
  const requestConfirm = useCallback((options = {}) => new Promise((resolve) => {
    resolverRef.current = resolve;
    setDialog({ isOpen: true, ...DEFAULT_OPTIONS, ...options });
  }), []);

  // Đóng modal và trả kết quả cho handler đã yêu cầu xác nhận.
  const finish = useCallback((confirmed) => {
    setDialog((current) => ({ ...current, isOpen: false }));
    resolverRef.current?.(confirmed);
    resolverRef.current = null;
  }, []);

  return {
    requestConfirm,
    confirmDialogProps: {
      ...dialog,
      onConfirm: () => finish(true),
      onClose: () => finish(false),
    },
  };
}
