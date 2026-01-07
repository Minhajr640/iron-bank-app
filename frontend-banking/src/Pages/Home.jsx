
import Homeslides from "../Components/homeslides/Homeslides"
import Openaccbutton from "../Components/openaccbutton"
import { Link } from "react-router-dom"


// this is the landing page
//box is the header element with the logo and navbars
//homseslides is an image

function Home({loggedIn}) {
    return(
    <>
      <div className="home-box">
        <Homeslides/>
        <div className="home-button-p">
          <p>New to IronBank?</p>
        <Openaccbutton loggedIn={loggedIn}/>
        </div>
      </div>
    </>
    )
}

export default Home