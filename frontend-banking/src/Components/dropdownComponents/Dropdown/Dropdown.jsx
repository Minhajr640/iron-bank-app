import React from 'react'
import "./Dropdown.css"
import { useState } from 'react';
import { useEffect, useRef } from 'react';
import DropdownButton from '../DropdownButton/DropdownButton';
import DropdownContent from '../DropdownContent/DropdownContent';

/*
The dropdown component allows me to use a dropdown box.
It is used in the Box.jsx, TransferformC.jsx, and TransactionsC.jsx file.
 */
const Dropdown = ({buttonText,content, showArrow}) => {

    const [open, setOpen] = useState(false);
    const [dropdownTop, setDropdownTop] = useState(0);
    const [dropdownLeft, setDropdownLeft] = useState(null);

    const dropdownRef = useRef();
    const buttonRef = useRef();
    const contentRef = useRef();




    const toggleDropdown = () => {
        if(!open) {
            const spaceReamaining = window.innerHeight - buttonRef.current.getBoundingClientRect().bottom;
            const contentHeight = contentRef.current.clientHeight;
            const topPosition = spaceReamaining > contentHeight ? null : spaceReamaining-contentHeight;
            setDropdownTop(topPosition);

            const buttonRect = buttonRef.current.getBoundingClientRect();
            const contentWidth = contentRef.current.clientWidth;
            const spaceOnRight = window.innerWidth - buttonRect.right;

            if(spaceOnRight < contentWidth) {
                setDropdownLeft('right');
            } else {
                setDropdownLeft('left');
            }
        }
        setOpen((open) => !open);
    };

    useEffect(() => {
        const handler = (event) => {
            if(dropdownRef.current &&
                !dropdownRef.current.contains(event.target)) {
                    setOpen(false);
                }
        };
        document.addEventListener("click", handler)

        return () => {
            document.removeEventListener("click",handler)
        };
        
    }, [])


  return (
    <div className='dropdown' ref={dropdownRef}>
        <DropdownButton ref ={buttonRef} toggle={toggleDropdown} open={open} showArrow={showArrow}>{buttonText}</DropdownButton>
        <DropdownContent top={dropdownTop} left={dropdownLeft} ref = {contentRef} open={open}>{content}</DropdownContent>
    </div>
  )
}

export default Dropdown