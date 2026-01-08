
import './App.css'
import './index.css'
import Home from './Pages/Home'
import AccFormPage from './Pages/AccFormPage'
import OlbProfileCreation from './Pages/OlbProfileCreation'

import {BrowserRouter as Router, Routes, Route} from 'react-router-dom'
import AccountChoicePage from './Pages/AccountChoicePaage'
import AccountLoginPage from './Pages/AccountLoginPage'
import ProtectedRoute from './ProtectedRoute'
import AccDashBoardPage from './Pages/AccDashboardPage'
import TransferFormPage from './Pages/TransferFormPage'
import TransactionsPage from './Pages/TransactionsPage'
import { useState } from 'react'
import Box from './Components/Box'
import ProfileDashboardPage from './Pages/ProfileDashboardPage'
import FindProfilePage from './Pages/FindProfilePage'




function App() {

  const [loggedIn, setLoggedIn] = useState(!!localStorage.getItem("jwtToken"));

  return (
  <div id="bigcontainer">
    <Router>
      <Box loggedIn={loggedIn} setLoggedIn={setLoggedIn}/>
      <Routes>
      <Route path="/" element={<Home loggedIn={loggedIn}/>}/>
      <Route path="/application" element={<AccFormPage/>}/>
      <Route path="/findprofile" element={<FindProfilePage/>}/>
      <Route path="/olbprofilecreation" element={<OlbProfileCreation/>}/>
      <Route path="/accountchoice" element={<AccountChoicePage/>}/>
      <Route path="/accountlogin" element={<AccountLoginPage setLoggedIn={setLoggedIn}/>}/>
      <Route path="/accDashboard" element={<ProtectedRoute><AccDashBoardPage setLoggedIn={setLoggedIn}/></ProtectedRoute>}/>
      <Route path="/transferform" element={<ProtectedRoute><TransferFormPage/></ProtectedRoute>}/>
      <Route path="/transactions/:accountNumber" element={<ProtectedRoute><TransactionsPage/></ProtectedRoute>}/>
      <Route path="/profile" element={<ProtectedRoute><ProfileDashboardPage/></ProtectedRoute>} />
      </Routes>
    </Router>
  </div>
  )
}

export default App
