import { useState } from 'react';
import Button from './Button';
import Modal from './Modal';

// Modal dùng chung cho các thao tác cần người dùng nhập lý do.
export default function ReasonModal({
  isOpen,
  title = 'Nhập lý do',
  label = 'Lý do',
  placeholder = 'Nhập lý do...',
  confirmText = 'Xác nhận',
  cancelText = 'Hủy',
  variant = 'danger',
  required = true,
  isLoading = false,
  onConfirm,
  onClose,
}) {
  const [reason, setReason] = useState('');
  const [error, setError] = useState('');

  // Đóng modal đồng thời xóa dữ liệu để lần mở sau luôn sạch.
  const handleClose = () => {
    setReason('');
    setError('');
    onClose();
  };

  // VALIDATE FORM: Kiểm tra lý do bắt buộc trước khi thực hiện thao tác.
  const handleConfirm = () => {
    const normalizedReason = reason.trim();
    if (required && !normalizedReason) {
      setError('Vui lòng nhập lý do');
      return;
    }
    onConfirm(normalizedReason);
    setReason('');
    setError('');
  };

  return (
    <Modal isOpen={isOpen} onClose={() => !isLoading && handleClose()} title={title}>
      <label className="mb-2 block text-sm font-semibold text-slate-700" htmlFor="reason-modal-input">
        {label}{required ? ' *' : ''}
      </label>
      <textarea
        id="reason-modal-input"
        rows={4}
        value={reason}
        placeholder={placeholder}
        disabled={isLoading}
        onChange={(event) => {
          setReason(event.target.value);
          if (error) setError('');
        }}
        className="w-full resize-none rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none transition focus:border-primary focus:ring-2 focus:ring-primary/10 disabled:bg-slate-100"
      />
      {error && <p className="mt-1 text-xs font-medium text-danger">{error}</p>}

      {/* Nút hủy và xác nhận lý do */}
      <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
        <Button type="button" variant="outline" disabled={isLoading} onClick={handleClose}>
          {cancelText}
        </Button>
        <Button type="button" variant={variant} isLoading={isLoading} onClick={handleConfirm}>
          {confirmText}
        </Button>
      </div>
    </Modal>
  );
}
