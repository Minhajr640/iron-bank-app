import { Link } from "react-router-dom"

function Openaccbutton( {loggedIn} ) {
    return(
    <div className="openaccbutton"> 
        {!loggedIn && 
        <Link to="/application">
        <button>Apply for an account today</button>
        </Link>
        }
        {loggedIn && 
        <Link to="/application">
        <button>Open a new Account</button>
        </Link>
        }
    </div>
    )
}

export default Openaccbutton
