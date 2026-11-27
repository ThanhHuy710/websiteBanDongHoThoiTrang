import { useId, forwardRef } from 'react';

const Input = forwardRef(({
  label,
  error,
  icon: Icon,
  rightElement,
  className = '',
  id,
  ...props
}, ref) => {
  const generatedId = useId();
  const inputId = id || generatedId;
  
  return (
    <div className={`flex flex-col w-full font-sans ${className}`}>
      {label && (
        <label htmlFor={inputId} className="mb-1.5 text-sm font-medium text-gray-700">
          {label}
        </label>
      )}
      <div className="relative">
        {Icon && (
          <div className="absolute inset-y-0 left-0 pl-3 flex items-center pointer-events-none text-gray-400">
            <Icon className="h-5 w-5" />
          </div>
        )}
        <input
          ref={ref}
          id={inputId}
          className={`
            w-full px-4 py-2.5 bg-white border rounded-luxury transition-colors focus:outline-none focus:ring-1
            ${Icon ? 'pl-10' : ''}
            ${rightElement ? 'pr-10' : ''}
            ${error 
              ? 'border-danger focus:border-danger focus:ring-danger text-danger' 
              : 'border-gray-300 focus:border-primary focus:ring-primary'
            }
          `}
          {...props}
        />
        {rightElement && (
          <div className="absolute inset-y-0 right-0 pr-3 flex items-center">
            {rightElement}
          </div>
        )}
      </div>
      {error && (
        <p className="mt-1.5 text-sm text-danger">{error}</p>
      )}
    </div>
  );
});

export default Input;
