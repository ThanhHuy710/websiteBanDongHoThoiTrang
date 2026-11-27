import { useState } from 'react';
import ProductListHeader from './components/ProductListHeader';
import ProductFilter from './components/ProductFilter';
import ProductTable from './components/tables/ProductTable';
import ProductFormModal from './components/ProductFormModal';
import ProductDetailModal from './components/ProductDetailModal';
import useProductManagement from './hooks/useProductManagement';
import { Plus, Filter, Search } from 'lucide-react';
import Pagination from '../../../components/ui/Pagination';
import ConfirmModal from '../../../components/ui/ConfirmModal';
//components cha,người quản lý màn hình, lấy logic từ hook rồi phân phát cho component con.
export default function ProductList() {
  //gọi hooks Product để lấy dữ liệu và các hàm xử lý
  const {
    products,
    loading,
    filters,
    handleFilterChange,
    clearFilters,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    brands,
    watchTypes,
    movementTypes,
    dialShapes,
    styles,
    glassMaterials,
    strapMaterials,
    watchCategory,
    isModalOpen,
    setIsModalOpen,
    isDetailModalOpen,
    setIsDetailModalOpen,
    selectedProduct,
    editingId,
    isSubmitting,
    formData,
    formErrors,
    handleFormChange,
    handleVariantChange,
    addVariant,
    removeVariant,
    setVariantImage,
    handleSearch,
    openAddModal,
    openEditModal,
    openDetailModal,
    handleSoftDelete,
    onSubmitForm,
    calculateDisplayPrice,
    calculateTotalStock,
    confirmDialogProps,
  } = useProductManagement();

  const [isFilterOpen, setIsFilterOpen] = useState(false);

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      {/* Header outside the white card */}
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <ProductListHeader />
          </div>

          <form onSubmit={handleSearch} className="flex flex-1 flex-col md:flex-row gap-4 w-full xl:w-3/4 items-center justify-between">
            <div className="flex justify-center flex-1 w-full">
              <div className="relative w-full max-w-md">
                <Search className="absolute left-4 top-1/2 -translate-y-1/2 text-slate-400" size={18} />
                <input
                  type="text"
                  placeholder="Tìm kiếm sản phẩm (tên, thương hiệu)..."
                  value={filters.keyword}
                  onChange={(e) => handleFilterChange('keyword', e.target.value)}
                  className="w-full pl-11 pr-4 py-2.5 border-2 border-slate-300 bg-slate-50 rounded-full focus:outline-none focus:ring-4 focus:ring-primary/10 focus:border-primary focus:bg-white transition-all text-sm font-medium text-slate-700"
                />
              </div>
            </div>
            
            <div className="flex flex-wrap md:flex-nowrap gap-3 shrink-0 w-full md:w-auto justify-end">
              <button
                type="button"
                onClick={() => setIsFilterOpen(true)}
                className="flex items-center gap-2 px-5 py-2.5 border-2 border-slate-300 text-slate-700 bg-slate-50 rounded-lg hover:bg-slate-100 hover:border-slate-400 transition-all font-semibold text-sm outline-none shadow-sm"
              >
                <Filter size={18} />
                Bộ lọc Nâng Cao
              </button>
              <button
                type="button"
                onClick={openAddModal}
                className="flex items-center gap-2 px-5 py-2.5 bg-primary hover:bg-slate-800 text-white font-semibold rounded-lg transition-colors shadow-sm outline-none text-sm"
              >
                <Plus size={18} />
                Thêm mới
              </button>
            </div>
          </form>
        </div>
      </div>

      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        <ProductTable 
          products={products}
          loading={loading}
          onDetail={openDetailModal}
          onEdit={openEditModal}
          onDelete={handleSoftDelete}
          calculateDisplayPrice={calculateDisplayPrice}
          calculateTotalStock={calculateTotalStock}
        />
        
        <div className="shrink-0 p-4 border-t border-slate-200 bg-white">
          <Pagination
            currentPage={page}
            totalPages={totalPages}
            totalElements={totalElements}
            limit={limit}
            onChangePage={setPage}
            onChangeLimit={setLimit}
          />
        </div>
      </div>

      {/* Slide-out Filter */}
      <ProductFilter 
        filters={filters}
        handleFilterChange={handleFilterChange}
        onSearch={handleSearch}
        clearFilters={clearFilters}
        isOpen={isFilterOpen}
        onClose={() => setIsFilterOpen(false)}
        options={{
          brands,
          watchTypes,
          movementTypes,
          styles,
          glassMaterials,
          dialShapes,
          categories: watchCategory ? [watchCategory] : []
        }}
      />

      <ProductFormModal 
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        editingId={editingId}
        isSubmitting={isSubmitting}
        onSubmit={onSubmitForm}
        formData={formData}
        errors={formErrors}
        onChange={handleFormChange}
        onVariantChange={handleVariantChange}
        onAddVariant={addVariant}
        onRemoveVariant={removeVariant}
        onVariantImageChange={setVariantImage}
        masterData={{
          brands,
          watchTypes,
          movementTypes,
          dialShapes,
          styles,
          glassMaterials,
          strapMaterials,
          categories: watchCategory ? [watchCategory] : []
        }}
      />

      <ProductDetailModal
        isOpen={isDetailModalOpen}
        onClose={() => setIsDetailModalOpen(false)}
        product={selectedProduct}
        calculateDisplayPrice={calculateDisplayPrice}
        calculateTotalStock={calculateTotalStock}
      />

      {/* Modal xác nhận ẩn sản phẩm */}
      <ConfirmModal {...confirmDialogProps} />
    </div>
  );
}
