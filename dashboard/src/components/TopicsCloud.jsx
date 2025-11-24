import React from 'react';
import { BarChart, Bar, XAxis, YAxis, CartesianGrid, Tooltip, ResponsiveContainer } from 'recharts';

/**
 * Topics Cloud / Bar Chart
 * Displays top topics by frequency
 */
function TopicsCloud({ topics }) {
  if (!topics || topics.length === 0) {
    return <div className="no-data">No topic data available</div>;
  }

  // Transform data for recharts
  const chartData = topics.map(topic => ({
    name: topic.topic.replace(/_/g, ' '),
    count: topic.count
  }));

  return (
    <ResponsiveContainer width="100%" height={300}>
      <BarChart data={chartData} layout="horizontal">
        <CartesianGrid strokeDasharray="3 3" />
        <XAxis type="number" />
        <YAxis dataKey="name" type="category" width={150} />
        <Tooltip />
        <Bar dataKey="count" fill="#2196f3" name="Message Count" />
      </BarChart>
    </ResponsiveContainer>
  );
}

export default TopicsCloud;
