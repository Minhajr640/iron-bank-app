import React, { forwardRef } from 'react'
import "./DropdownContent.css";

const DropdownContent = forwardRef((props, ref) => {
    const {children, open, top, left} = props;
const style = {
  top: top ? `${top}px` : "100%"
};
if(left === 'right') {
  style.right = 0;
} else if (left === 'left') {
  style.left = 0;
}

  return (
    <div ref={ref} className={`dropdown-content ${open ? "content-open" : null}`} style={style}>
    {children}
    </div>
  )
});

export default DropdownContent