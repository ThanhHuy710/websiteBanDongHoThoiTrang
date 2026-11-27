import Button from './Button';
import Modal from './Modal';

// Modal xác nhận dùng chung cho các thao tác có lựa chọn đồng ý hoặc hủy.
export default function ConfirmModal({
  isOpen,
  title = 'Xác nhận thao tác',
  message,
  confirmText = 'Xác nhận',
  cancelText = 'Hủy',
  variant = 'primary',
  isLoading = false,
  onConfirm,
  onClose,
}) {
  return (
    <Modal
      isOpen={isOpen}
      onClose={() => !isLoading && onClose()}
      title={title}
    >
      <p className="text-base leading-6 text-slate-700">{message}</p>

      {/* Nút hủy và xác nhận thao tác */}
      <div className="mt-6 flex justify-end gap-3 border-t border-slate-100 pt-4">
        <Button type="button" variant="outline" disabled={isLoading} onClick={onClose}>
          {cancelText}
        </Button>
        <Button type="button" variant={variant} isLoading={isLoading} onClick={onConfirm}>
          {confirmText}
        </Button>
      </div>
    </Modal>
  );
}
