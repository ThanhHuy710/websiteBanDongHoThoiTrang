export const WARRANTY_CLAIM_TYPE_LABELS = {
  NORMAL_REPAIR: 'Bảo hành chính hãng',
  BATTERY_REPLACEMENT: 'Thay pin trọn đời',
  OILING: 'Lau dầu',
  GLASS_POLISHING: 'Đánh bóng',
};

export const getWarrantyClaimTypeLabel = (claimType) =>
  WARRANTY_CLAIM_TYPE_LABELS[claimType] || claimType || 'Chưa xác định';

export const getWarrantyStatusLabel = (status, claimType) => {
  if (status === 'FIXING') {
    return claimType === 'NORMAL_REPAIR'
      ? 'Đang bảo hành tại hãng'
      : 'Đang xử lý tại chi nhánh';
  }
  const labels = {
    PENDING: 'Chờ duyệt',
    APPROVED_WAITING_SEND: 'Chờ gửi máy',
    REJECTED: 'Đã từ chối',
    RECEIVING: 'Đã nhận máy',
    COMPLETED: 'Hoàn tất',
  };
  return labels[status] || status;
};
