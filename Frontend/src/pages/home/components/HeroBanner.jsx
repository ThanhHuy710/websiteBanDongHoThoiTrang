import { Link } from 'react-router-dom';
import { useSiteSettings } from '../../../utils/siteSettings';

const HeroBanner = () => {
  const { bannerUrl, heroEyebrow, heroTitle, heroDescription } = useSiteSettings();

  return (
    <div className="relative h-[60vh] md:h-[80vh] w-full flex items-center justify-center overflow-hidden">
      {/* Background Image */}
      <div className="absolute inset-0 z-0">
        <img
          src={bannerUrl}
          alt="Luxury Watch Collection"
          className="w-full h-full object-cover"
        />
        {/* Dark Overlay for Text Readability */}
        <div className="absolute inset-0 bg-black/50"></div>
      </div>

      {/* Content */}
      <div className="relative z-10 text-center px-4 max-w-4xl mx-auto mt-12 md:mt-16">
        <p className="font-sans text-gold tracking-[0.2em] uppercase text-xs md:text-sm font-medium mb-3 md:mb-4">
          {heroEyebrow}
        </p>
        <h1 className=" text-white text-4xl md:text-7xl font-bold leading-tight mb-4 md:mb-6">
          {heroTitle}
        </h1>
        <p className="font-sans text-gray-200 text-sm md:text-lg mb-8 md:mb-10 max-w-2xl mx-auto">
          {heroDescription}
        </p>
        <Link
          to="/products"
          className="inline-block bg-gold text-primary font-sans font-semibold px-6 py-3 md:px-8 md:py-3.5 rounded-luxury hover:bg-white hover:text-primary hover:shadow-card-hover transition-all duration-300"
        >
          Khám Phá Ngay
        </Link>
      </div>
    </div>
  );
};

export default HeroBanner;
