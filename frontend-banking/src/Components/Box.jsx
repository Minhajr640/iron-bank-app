import { RxHamburgerMenu } from "react-icons/rx";
import { GoPersonFill } from "react-icons/go";
import { Link } from "react-router-dom";
import Dropdown from "../Components/dropdownComponents/Dropdown/Dropdown";
import DropdownItem from "../Components/dropdownComponents/DropdownItem/DropdownItem";
import { useNavigate } from "react-router-dom";



function Box({loggedIn,setLoggedIn}) {
    const navigate= useNavigate();



    const handleLogout = () => {
        localStorage.removeItem('jwtToken');
        localStorage.removeItem('olBankingId');
        setLoggedIn(false);
        navigate('/');

    }

   
    return( 
        <div className="home-header">
            <Dropdown
                className="box-hamburger"
                buttonText={<RxHamburgerMenu/>}
                showArrow={false}
                content={
                    <div>
                    {!loggedIn && (
                    <div>
                    
                        <DropdownItem>
                            <Link to="/findprofile">
                                Register Online
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <Link to="/accountlogin">
                                login
                            </Link>
                        </DropdownItem>
                    </div>
                    )}
                    {loggedIn && (
                    <div>
                        <DropdownItem>
                            <Link to="/ironbank/profile">
                                view profile
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <button onClick={handleLogout}>Logout</button>
                        </DropdownItem>
                    </div>
                    )}
                    </div>
                }
            />
            <Link to="/">
            <h1 className="logo">IronBank</h1>
            </Link>
            <Dropdown
            className="box-person"
                buttonText={<GoPersonFill />}
                showArrow={false}
                content={
                    <div>
                    {!loggedIn && (
                    <div>
                    
                        <DropdownItem>
                            <Link to="/findprofile">
                                Register Online
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <Link to="/accountlogin">
                                login
                            </Link>
                        </DropdownItem>
                    </div>
                    )}
                    {loggedIn && (
                    <div>
                        <DropdownItem>
                            <Link to="/ironbank/profile">
                                view profile
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <button onClick={handleLogout}>Logout</button>
                        </DropdownItem>
                    </div>
                    )}
                    </div>
                }
            />
        </div>
    )

}

export default Box