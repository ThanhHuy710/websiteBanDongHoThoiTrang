
export default function AttributeListHeader({ title }) {
  return (
    <div>
      <h1 className="text-2xl  font-bold text-primary">
        Quản lý {title}
      </h1>
      <p className="text-sm text-gray-500 mt-1">
        Thêm, sửa, xóa và quản lý danh sách {title.toLowerCase()}
      </p>
    </div>
  );
}
