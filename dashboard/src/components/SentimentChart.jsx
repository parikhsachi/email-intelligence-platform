import React from 'react';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, Tooltip, Legend, ResponsiveContainer } from 'recharts';

/**
 * Sentiment Trends Chart
 * Displays satisfaction and frustration trends over time
 */
function SentimentChart({ data }) {
  if (!data || data.length === 0) {
    return <div className="no-data">No sentiment data available</div>;
  }

  // Transform data for recharts
  const chartData = data.map(point => ({
    date: point.date,
    satisfaction: (point.avgSatisfaction * 100).toFixed(1),
    frustration: (point.avgFrustration * 100).toFixed(1),
    emails: point.emailCount
  }));

  return (
    <ResponsiveContainer width="100%" height={300}>
      <LineChart data={chartData}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="date" />
        <YAxis label={{ value: 'Percentage', angle: -90, position: 'insideLeft' }} />
        <Tooltip />
        <Legend />
        <Line 
          type="monotone" 
          dataKey="satisfaction" 
          stroke="#4caf50" 
          name="Satisfaction" 
          strokeWidth={2}
        />
        <Line 
          type="monotone" 
          dataKey="frustration" 
          stroke="#f44336" 
          name="Frustration" 
          strokeWidth={2}
        />
      </LineChart>
    </ResponsiveContainer>
  );
}

export default SentimentChart;
