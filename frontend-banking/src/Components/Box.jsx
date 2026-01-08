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
                                <button>Register Online</button>
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <Link to="/accountlogin">
                                <button>login</button>
                            </Link>
                        </DropdownItem>
                    </div>
                    )}
                    {loggedIn && (
                    <div>
                        <DropdownItem>
                            <Link to="/ironbank/profile">
                                <button>View profile</button>
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <button to='/accDashboard'>Dashboard</button>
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
                    <div className="logged-in-header">
                    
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
                    <div className="logged-in-header">
                        <DropdownItem>
                            <Link to="/profile">
                                <button>View profile</button>
                            </Link>
                        </DropdownItem>
                        <DropdownItem>
                            <Link to='/accDashboard'>
                            <button>Dashboard</button>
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