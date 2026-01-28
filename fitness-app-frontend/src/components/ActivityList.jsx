import React, { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { Grid2, Card, CardContent, Typography } from "@mui/material";
import { getActivities } from "../services/api"; // Ensure this path matches your project structure

const ActivityList = () => {
  const [activities, setActivities] = useState([]);
  const navigate = useNavigate();

  const fetchActivities = async () => {
    try {
      const response = await getActivities();
      setActivities(response.data);
    } catch (error) {
      console.error(error);
    }
  };

  useEffect(() => {
    fetchActivities();
  }, []);

  return (
    <Grid2 container spacing={2}>
      {activities.map((activity) => (
        <Grid2 item xs={12} sm={6} md={4} key={activity.id}>
          <Card 
            onClick={() => navigate(`/activities/${activity.id}`)} 
            sx={{ cursor: 'pointer' }}
          >
            <CardContent>
              <Typography variant="h6">{activity.type}</Typography>
              <Typography>Duration: {activity.duration}</Typography>
              <Typography>Calories: {activity.caloriesBurned}</Typography>
            </CardContent>
          </Card>
        </Grid2>
      ))}
    </Grid2>
  );
};

export default ActivityList;