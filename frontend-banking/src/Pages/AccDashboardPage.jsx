import AccDashboardC from "../Components/accDashboard/AccDashboardC";
import Box from "../Components/Box"
function AccDashBoardPage({setLoggedIn}) {
    return (
        <div>

            <AccDashboardC setLoggedIn={setLoggedIn}/>
        </div>
    );
}

export default AccDashBoardPage;