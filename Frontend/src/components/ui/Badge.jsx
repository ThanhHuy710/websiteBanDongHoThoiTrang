
export default function Badge({
  children,
  variant = 'default',
  className = '',
}) {
  const baseClasses = 'inline-flex items-center px-2.5 py-0.5 rounded-luxury text-xs font-medium font-sans uppercase tracking-wider';
  
  const variants = {
    default: 'bg-gray-100 text-gray-800',
    success: 'bg-green-100 text-green-800',
    warning: 'bg-yellow-100 text-yellow-800',
    danger: 'bg-red-100 text-danger',
  };

  return (
    <span className={`${baseClasses} ${variants[variant] || variants.default} ${className}`}>
      {children}
    </span>
  );
}
