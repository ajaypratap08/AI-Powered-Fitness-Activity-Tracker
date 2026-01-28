import { Button, Box } from "@mui/material"
import { useContext, useEffect, useState } from "react"
import { useDispatch } from "react-redux"
import { Navigate, Route, BrowserRouter as Router, Routes } from "react-router-dom"
import { AuthContext } from "react-oauth2-code-pkce"
import { setCredentials } from "./store/authSlice"
import ActivityForm from "./components/ActivityForm"
import ActivityDetail from "./components/ActivityDetail"
import ActivityList from "./components/ActivityList"


const ActivitiesPage = () => {
  return (
    <Box component="section" sx={{ p: 2, border: '1px dashed grey' }}>
      <ActivityForm onActivitesAdded={() => window.location.reload()} />
      <ActivityList />
    </Box>
  )
}

function App() {
  const { token, tokenData, logIn } = useContext(AuthContext)
  const dispatch = useDispatch()
  const [authReady, setAuthReady] = useState(false)

  useEffect(() => {
    if (token) {
      dispatch(setCredentials({ token, user: tokenData }))
      setAuthReady(true)
    }
  }, [token, tokenData, dispatch])

  return (
    <Router>
      {!token ? (
        <Button
          variant="contained"
          color="secondary"
          onClick={() => logIn()}
        >
          LOGIN
        </Button>
      ) : (
        <Box component="section" sx={{ p: 2, border: '1px dashed grey' }}>
          <Routes>
            <Route path="/activities" element={<ActivitiesPage />} />
            <Route path="/activities/:id" elesment={<ActivityDetail />} />
            <Route
              path="/"
              element={
                token ? <Navigate to="/activities" replace /> : <div>Welcome Please Login</div>
              }
            />
          </Routes>
        </Box>
      )}
    </Router>
  )
}

export default App
