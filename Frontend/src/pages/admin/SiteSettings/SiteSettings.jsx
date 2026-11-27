import { useEffect, useRef, useState } from 'react';
import imageCompression from 'browser-image-compression';
import { Image, ImageUp, Loader2, RotateCcw, Save, Settings, Type } from 'lucide-react';
import toast from 'react-hot-toast';
import {
  DEFAULT_SITE_SETTINGS,
  readSiteSettings,
  saveSiteSettings,
} from '../../../utils/siteSettings';

const MAX_SOURCE_FILE_SIZE = 8 * 1024 * 1024;
const IMAGE_OPTIONS = {
  logo: { maxSizeMB: 0.25, maxWidthOrHeight: 900 },
  banner: { maxSizeMB: 0.8, maxWidthOrHeight: 1920 },
  loginBackground: { maxSizeMB: 0.8, maxWidthOrHeight: 1920 },
};

const IMAGE_URL_FIELDS = {
  logo: 'logoUrl',
  banner: 'bannerUrl',
  loginBackground: 'loginBackgroundUrl',
};

const fileToDataUrl = (file) =>
  new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(reader.result);
    reader.onerror = () => reject(new Error('Không thể đọc tệp hình ảnh.'));
    reader.readAsDataURL(file);
  });

function ImageSettingCard({ title, description, preview, file, error, inputRef, aspectClass, onSelect }) {
  return (
    <section className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
      <div className="mb-5 flex items-center gap-3">
        <span className="rounded-xl bg-amber-50 p-3 text-gold"><Image size={22} /></span>
        <div>
          <h2 className="text-lg font-bold text-gray-800">{title}</h2>
          <p className="text-sm text-gray-500">{description}</p>
        </div>
      </div>
      <div className={`flex items-center justify-center overflow-hidden rounded-xl border border-dashed border-gray-300 bg-slate-50 ${aspectClass}`}>
        {preview ? (
          <img src={preview} alt={title} className="h-full max-h-64 w-full object-cover" />
        ) : (
          <span className="text-3xl font-bold tracking-wider text-gold">WATCH STORE</span>
        )}
      </div>
      <input ref={inputRef} type="file" accept="image/*" className="hidden" onChange={(event) => onSelect(event.target.files?.[0])} />
      <button
        type="button"
        onClick={() => inputRef.current?.click()}
        className="mt-4 inline-flex items-center rounded-lg border border-primary px-4 py-2.5 text-sm font-semibold text-primary transition hover:bg-primary hover:text-white"
      >
        <ImageUp size={17} className="mr-2" />Chọn ảnh mới
      </button>
      {file && <p className="mt-2 text-xs text-gray-500">Đã chọn: {file.name}</p>}
      {error && <p className="mt-2 text-xs text-danger">{error}</p>}
    </section>
  );
}

export default function SiteSettings() {
  const initialSettings = readSiteSettings();
  const [savedSettings, setSavedSettings] = useState(initialSettings);
  const [formData, setFormData] = useState(initialSettings);
  const [files, setFiles] = useState({ logo: null, banner: null, loginBackground: null });
  const [errors, setErrors] = useState({});
  const [isSaving, setIsSaving] = useState(false);
  const logoInputRef = useRef(null);
  const bannerInputRef = useRef(null);
  const loginInputRef = useRef(null);
  const objectUrlsRef = useRef([]);

  useEffect(() => () => {
    objectUrlsRef.current.forEach((url) => URL.revokeObjectURL(url));
  }, []);

  const selectImage = async (type, file) => {
    if (!file) return;
    if (!file.type.startsWith('image/')) {
      setErrors((current) => ({ ...current, [type]: 'Vui lòng chọn đúng định dạng hình ảnh.' }));
      return;
    }
    if (file.size > MAX_SOURCE_FILE_SIZE) {
      setErrors((current) => ({ ...current, [type]: 'Ảnh gốc không được vượt quá 8 MB.' }));
      return;
    }

    try {
      const compressedFile = await imageCompression(file, {
        ...IMAGE_OPTIONS[type],
        useWebWorker: true,
      });
      const previewUrl = URL.createObjectURL(compressedFile);
      objectUrlsRef.current.push(previewUrl);
      setFiles((current) => ({ ...current, [type]: compressedFile }));
      setFormData((current) => ({ ...current, [IMAGE_URL_FIELDS[type]]: previewUrl }));
      setErrors((current) => ({ ...current, [type]: undefined }));
    } catch (error) {
      console.error(error);
      setErrors((current) => ({ ...current, [type]: 'Không thể xử lý hình ảnh này.' }));
    }
  };

  const handleTextChange = (event) => {
    const { name, value } = event.target;
    setFormData((current) => ({ ...current, [name]: value }));
    setErrors((current) => ({ ...current, [name]: undefined }));
  };

  // VALIDATE FORM: Kiểm tra nội dung banner và trạng thái xử lý ảnh trước khi lưu.
  const validate = () => {
    const nextErrors = {};
    if (!formData.heroEyebrow.trim()) nextErrors.heroEyebrow = 'Vui lòng nhập dòng giới thiệu.';
    if (!formData.heroTitle.trim()) nextErrors.heroTitle = 'Vui lòng nhập tiêu đề banner.';
    if (!formData.heroDescription.trim()) nextErrors.heroDescription = 'Vui lòng nhập nội dung banner.';
    if (formData.heroEyebrow.length > 100) nextErrors.heroEyebrow = 'Tối đa 100 ký tự.';
    if (formData.heroTitle.length > 150) nextErrors.heroTitle = 'Tối đa 150 ký tự.';
    if (formData.heroDescription.length > 350) nextErrors.heroDescription = 'Tối đa 350 ký tự.';
    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const handleSave = async () => {
    if (!validate()) return;
    try {
      setIsSaving(true);
      const newSettings = await saveSiteSettings({
        logoUrl: formData.logoUrl,
        bannerUrl: formData.bannerUrl,
        loginBackgroundUrl: formData.loginBackgroundUrl,
        heroEyebrow: formData.heroEyebrow.trim(),
        heroTitle: formData.heroTitle.trim(),
        heroDescription: formData.heroDescription.trim(),
      }, {
        logo: files.logo ? await fileToDataUrl(files.logo) : null,
        banner: files.banner ? await fileToDataUrl(files.banner) : null,
        loginBackground: files.loginBackground ? await fileToDataUrl(files.loginBackground) : null,
      });

      setSavedSettings(newSettings);
      setFormData(newSettings);
      setFiles({ logo: null, banner: null, loginBackground: null });
      toast.success('Đã cập nhật giao diện thành công!');
    } catch (error) {
      console.error(error);
      toast.error(error.message || 'Không thể ghi cấu hình vào source Frontend.');
    } finally {
      setIsSaving(false);
    }
  };

  const handleReset = () => {
    setFormData(DEFAULT_SITE_SETTINGS);
    setFiles({ logo: null, banner: null, loginBackground: null });
    setErrors({});
  };

  const comparableFields = ['logoUrl', 'bannerUrl', 'loginBackgroundUrl', 'heroEyebrow', 'heroTitle', 'heroDescription'];
  const hasChanges = Object.values(files).some(Boolean)
    || comparableFields.some((field) => formData[field] !== savedSettings[field]);

  return (
    <main className="space-y-6">
      <header className="border-b border-slate-200 pb-5">
        <h1 className="flex items-center gap-3 text-3xl font-bold text-primary">
          <Settings className="text-gold" />
          Cài đặt giao diện Website
        </h1>
        <p className="mt-2 text-sm text-gray-500">Cấu hình và ảnh được ghi vào source Frontend qua Vite, dùng chung cho mọi trình duyệt trên localhost.</p>
      </header>

      <div className="grid gap-6 xl:grid-cols-2">
        <ImageSettingCard
          title="Logo Website"
          description="Ảnh ngang, nền trong suốt. Logo mới sẽ hiển thị trực tiếp trên Header."
          preview={formData.logoUrl}
          file={files.logo}
          error={errors.logo}
          inputRef={logoInputRef}
          aspectClass="min-h-48 p-6 [&>img]:object-contain"
          onSelect={(file) => selectImage('logo', file)}
        />
        <ImageSettingCard
          title="Banner trang chủ"
          description="Khuyến nghị tỷ lệ 16:6, ảnh rõ nét."
          preview={formData.bannerUrl}
          file={files.banner}
          error={errors.banner}
          inputRef={bannerInputRef}
          aspectClass="aspect-[16/6]"
          onSelect={(file) => selectImage('banner', file)}
        />
        <ImageSettingCard
          title="Ảnh nền trang đăng nhập"
          description="Hiển thị ở cột trái của màn hình đăng nhập."
          preview={formData.loginBackgroundUrl}
          file={files.loginBackground}
          error={errors.loginBackground}
          inputRef={loginInputRef}
          aspectClass="aspect-[16/9]"
          onSelect={(file) => selectImage('loginBackground', file)}
        />

        <section className="rounded-2xl border border-gray-200 bg-white p-6 shadow-sm">
          <div className="mb-5 flex items-center gap-3">
            <span className="rounded-xl bg-blue-50 p-3 text-blue-600"><Type size={22} /></span>
            <div>
              <h2 className="text-lg font-bold text-gray-800">Nội dung Banner</h2>
              <p className="text-sm text-gray-500">Các nội dung hiển thị trên Banner trang chủ.</p>
            </div>
          </div>
          <div className="space-y-4">
            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">Dòng giới thiệu</label>
              <input name="heroEyebrow" value={formData.heroEyebrow} onChange={handleTextChange} className="w-full rounded-lg border border-gray-300 px-3 py-2.5 outline-none focus:border-primary focus:ring-1 focus:ring-primary" />
              {errors.heroEyebrow && <p className="mt-1 text-xs text-danger">{errors.heroEyebrow}</p>}
            </div>
            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">Tiêu đề chính</label>
              <input name="heroTitle" value={formData.heroTitle} onChange={handleTextChange} className="w-full rounded-lg border border-gray-300 px-3 py-2.5 outline-none focus:border-primary focus:ring-1 focus:ring-primary" />
              {errors.heroTitle && <p className="mt-1 text-xs text-danger">{errors.heroTitle}</p>}
            </div>
            <div>
              <label className="mb-1 block text-sm font-semibold text-gray-700">Nội dung mô tả</label>
              <textarea name="heroDescription" value={formData.heroDescription} onChange={handleTextChange} rows={5} className="w-full rounded-lg border border-gray-300 px-3 py-2.5 outline-none focus:border-primary focus:ring-1 focus:ring-primary" />
              {errors.heroDescription && <p className="mt-1 text-xs text-danger">{errors.heroDescription}</p>}
            </div>
          </div>
        </section>
      </div>

      <footer className="flex flex-col justify-end gap-3 rounded-2xl border border-gray-200 bg-white p-5 shadow-sm sm:flex-row">
        <button type="button" disabled={isSaving} onClick={handleReset} className="inline-flex items-center justify-center rounded-lg border border-gray-300 px-5 py-2.5 font-semibold text-gray-600 transition hover:bg-gray-50 disabled:opacity-50">
          <RotateCcw size={17} className="mr-2" />Khôi phục mặc định
        </button>
        <button type="button" disabled={isSaving || !hasChanges} onClick={handleSave} className="inline-flex items-center justify-center rounded-lg bg-primary px-6 py-2.5 font-semibold text-white shadow-sm transition hover:bg-slate-800 disabled:cursor-not-allowed disabled:opacity-50">
          {isSaving ? <Loader2 size={18} className="mr-2 animate-spin" /> : <Save size={18} className="mr-2" />}
          {isSaving ? 'Đang lưu...' : 'Lưu thay đổi'}
        </button>
      </footer>
    </main>
  );
}
