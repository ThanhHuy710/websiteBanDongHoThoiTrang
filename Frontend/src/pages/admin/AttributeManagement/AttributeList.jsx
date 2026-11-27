import AttributeListHeader from './components/AttributeListHeader';
import AttributeFilter from './components/AttributeFilter';
import AttributeTable from './components/tables/AttributeTable';
import AttributeFormModal from './components/AttributeFormModal';
import useAttributeManagement from './hooks/useAttributeManagement';
import Pagination from '../../../components/ui/Pagination';
import ConfirmModal from '../../../components/ui/ConfirmModal';

export default function AttributeList({ title, service, isBrand = false }) {
  const {
    items,
    loading,
    search,
    setSearch,
    page,
    setPage,
    limit,
    setLimit,
    totalPages,
    totalElements,
    isModalOpen,
    setIsModalOpen,
    editingId,
    isSubmitting,
    formData,
    errors,
    handleFormChange,
    handleSearch,
    openAddModal,
    openEditModal,
    handleSoftDelete,
    onSubmitForm,
    origins,
    confirmDialogProps,
  } = useAttributeManagement({ service, isBrand });

  return (
    <div className="flex flex-col h-[calc(100vh-2rem)] space-y-4 relative overflow-hidden text-sm">
      <div className="shrink-0 bg-white rounded-xl shadow-sm p-4 border border-gray-100">
        <div className="flex flex-col xl:flex-row items-center justify-between gap-4">
          <div className="flex items-center gap-3 w-full xl:w-1/4">
            <AttributeListHeader title={title} onAdd={openAddModal} />
          </div>
          <AttributeFilter
            search={search}
            setSearch={setSearch}
            onSearch={handleSearch}
            onAdd={openAddModal}
          />
        </div>
      </div>

      <div className="flex-1 bg-white rounded-xl shadow-sm border border-slate-200 flex flex-col overflow-hidden relative">
        <AttributeTable
          items={items}
          loading={loading}
          onEdit={openEditModal}
          onDelete={handleSoftDelete}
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

      <AttributeFormModal
        title={title}
        isOpen={isModalOpen}
        onClose={() => setIsModalOpen(false)}
        editingId={editingId}
        isSubmitting={isSubmitting}
        onSubmit={onSubmitForm}
        formData={formData}
        errors={errors}
        onChange={handleFormChange}
        isBrand={isBrand}
        origins={origins}
      />

      {/* Modal xác nhận xóa thuộc tính */}
      <ConfirmModal {...confirmDialogProps} />
    </div>
  );
}
