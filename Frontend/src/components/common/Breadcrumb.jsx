import { Link } from 'react-router-dom';
import { ChevronRight, Home } from 'lucide-react';

export default function Breadcrumb({ items = [] }) {
  if (!items || items.length === 0) return null;

  return (
    <nav aria-label="Breadcrumb" className="py-3 font-sans">
      <ol className="flex items-center space-x-2 text-sm text-gray-500 flex-wrap">
        <li>
          <Link to="/" className="hover:text-primary transition-colors flex items-center">
            <Home className="w-4 h-4" />
            <span className="sr-only">Trang chủ</span>
          </Link>
        </li>
        
        {items.map((item, index) => {
          const isLast = index === items.length - 1;
          
          return (
            <li key={index} className="flex items-center">
              <ChevronRight className="w-3.5 h-3.5 mx-1.5 text-gray-400 shrink-0" />
              {isLast ? (
                <span className="text-primary font-medium line-clamp-1" aria-current="page">
                  {item.label}
                </span>
              ) : (
                <Link
                  to={item.link || '#'}
                  className="hover:text-gray-800 transition-colors line-clamp-1"
                >
                  {item.label}
                </Link>
              )}
            </li>
          );
        })}
      </ol>
    </nav>
  );
}
