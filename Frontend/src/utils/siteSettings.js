import currentSiteSettings from '../config/siteSettings';

export const DEFAULT_SITE_SETTINGS = {
  logoUrl: '',
  bannerUrl: 'https://images.unsplash.com/photo-1523170335258-f5ed11844a49?q=80&w=2080&auto=format&fit=crop',
  loginBackgroundUrl: 'https://images.unsplash.com/photo-1523170335258-f5ed11844a49?q=80&w=2080&auto=format&fit=crop',
  heroEyebrow: 'Bộ sưu tập mới nhất 2026',
  heroTitle: 'Khám Phá Tuyệt Tác Thời Gian',
  heroDescription: 'Sự kết hợp hoàn hảo giữa thiết kế sang trọng và bộ máy Thụy Sĩ tinh xảo. Nâng tầm đẳng cấp quý phái của bạn.',
  updatedAt: null,
};

export const readSiteSettings = () => ({
  ...DEFAULT_SITE_SETTINGS,
  ...currentSiteSettings,
});

export const saveSiteSettings = async (settings, images = {}) => {
  const response = await fetch('/__site-settings', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ settings, images }),
  });
  const result = await response.json();
  if (!response.ok || !result.success) {
    throw new Error(result.message || 'Không thể ghi file cấu hình Site Settings.');
  }
  return result.data;
};

// Hook đọc cấu hình giao diện dùng chung cho logo, banner và trang đăng nhập.
export const useSiteSettings = () => readSiteSettings();
