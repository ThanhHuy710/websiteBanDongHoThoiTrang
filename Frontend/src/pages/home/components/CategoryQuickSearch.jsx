import { Link } from 'react-router-dom';

const categories = [
  { id: 1, name: 'Đồng Hồ Nam', image: '/danhmuc/donghonam.png', link: '/products?watchTypeId=type-01' },
  { id: 2, name: 'Đồng Hồ Nữ', image: '/danhmuc/donghonu.png', link: '/products?watchTypeId=type-02' },
  { id: 3, name: 'Đồng Hồ Đôi', image: '/danhmuc/donghodoi.png', link: '/products?watchTypeId=type-03' },
  { id: 4, name: 'Đồng Hồ Cơ', image: '/danhmuc/donghoco.png', link: '/products?movementTypeId=mov-02' },
];

const CategoryQuickSearch = () => {
  return (
    <section className="py-10 md:py-16 bg-[#e7eef2]">
      <div className="container mx-auto px-4 max-w-7xl">
        <h2 className="text-2xl md:text-4xl  font-bold text-primary text-center mb-8 md:mb-12">
          Danh Mục Nổi Bật
        </h2>

        <div className="grid grid-cols-2 md:grid-cols-4 gap-3 md:gap-6">
          {categories.map((cat) => (
            <Link
              key={cat.id}
              to={cat.link}
              className="group relative overflow-hidden rounded-luxury shadow-card hover:shadow-card-hover transition-all duration-300 aspect-[4/5] block"
            >
              <img
                src={cat.image}
                alt={cat.name}
                className="w-full h-full object-cover group-hover:scale-110 transition-transform duration-700"
              />
              <div className="absolute inset-0 bg-gradient-to-t from-black/80 via-black/20 to-transparent"></div>
              <div className="absolute bottom-0 left-0 w-full p-4 text-center">
                <h3 className=" text-white text-base md:text-xl font-semibold group-hover:text-gold transition-colors">
                  {cat.name}
                </h3>
              </div>
            </Link>
          ))}
        </div>
      </div>
    </section>
  );
};

export default CategoryQuickSearch;
