import React from 'react';
import { AreaChart, Area, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

/**
 * Email Volume Chart
 * Displays daily email volume over time
 */
function VolumeChart({ data }) {
  if (!data || data.length === 0) {
    return <div className="no-data">No volume data available</div>;
  }

  // Transform data for recharts
  const chartData = data.map(point => ({
    date: point.date,
    count: point.count
  }));

  return (
    <ResponsiveContainer width="100%" height={300}>
      <AreaChart data={chartData}>
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis dataKey="date" />
        <YAxis label={{ value: 'Email Count', angle: -90, position: 'insideLeft' }} />
        <Tooltip />
        <Area 
          type="monotone" 
          dataKey="count" 
          stroke="#ff9800" 
          fill="#ff9800" 
          fillOpacity={0.6}
          name="Emails"
        />
      </AreaChart>
    </ResponsiveContainer>
  );
}

export default VolumeChart;
