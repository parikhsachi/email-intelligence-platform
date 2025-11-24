import React, { useState, useEffect } from 'react';
import SentimentChart from './components/SentimentChart';
import TopicsCloud from './components/TopicsCloud';
import VolumeChart from './components/VolumeChart';
import { analyticsClient } from './api/analyticsClient';
import './App.css';

/**
 * Email Intelligence Dashboard
 * 
 * Main dashboard application displaying email analytics:
 * - Sentiment trends over time
 * - Topic frequency analysis
 * - Email volume metrics
 * - Key performance indicators
 */
function App() {
  const [summary, setSummary] = useState(null);
  const [sentimentTrends, setSentimentTrends] = useState([]);
  const [topTopics, setTopTopics] = useState([]);
  const [volumeData, setVolumeData] = useState([]);
  const [loading, setLoading] = useState(true);
  const [dateRange, setDateRange] = useState({
    startDate: getDefaultStartDate(),
    endDate: getDefaultEndDate()
  });

  useEffect(() => {
    loadDashboardData();
  }, [dateRange]);

  const loadDashboardData = async () => {
    setLoading(true);
    try {
      // Load dashboard summary
      const summaryData = await analyticsClient.getDashboardSummary();
      setSummary(summaryData);

      // Load sentiment trends
      const trends = await analyticsClient.getSentimentTrends(
        dateRange.startDate,
        dateRange.endDate
      );
      setSentimentTrends(trends.data || []);

      // Load top topics
      const topics = await analyticsClient.getTopTopics(10);
      setTopTopics(topics.topics || []);

      // Load volume data
      const volume = await analyticsClient.getDailyVolume(
        dateRange.startDate,
        dateRange.endDate
      );
      setVolumeData(volume.data || []);

    } catch (error) {
      console.error('Error loading dashboard data:', error);
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="App">
      <header className="dashboard-header">
        <h1>📧 Email Intelligence Dashboard</h1>
        <p>Analytics-driven insights from customer email data</p>
      </header>

      {loading ? (
        <div className="loading">Loading analytics...</div>
      ) : (
        <>
          {/* KPI Cards */}
          <div className="kpi-section">
            <div className="kpi-card">
              <h3>Avg Satisfaction</h3>
              <div className="kpi-value">
                {(summary?.avgSatisfaction * 100 || 0).toFixed(1)}%
              </div>
              <div className="kpi-label">Last 7 days</div>
            </div>
            
            <div className="kpi-card">
              <h3>Avg Frustration</h3>
              <div className="kpi-value">
                {(summary?.avgFrustration * 100 || 0).toFixed(1)}%
              </div>
              <div className="kpi-label">Last 7 days</div>
            </div>
            
            <div className="kpi-card">
              <h3>Total Emails</h3>
              <div className="kpi-value">
                {summary?.totalEmails || 0}
              </div>
              <div className="kpi-label">Last 7 days</div>
            </div>
          </div>

          {/* Date Range Selector */}
          <div className="date-range-selector">
            <label>
              Start Date:
              <input
                type="date"
                value={dateRange.startDate}
                onChange={(e) => setDateRange({
                  ...dateRange,
                  startDate: e.target.value
                })}
              />
            </label>
            <label>
              End Date:
              <input
                type="date"
                value={dateRange.endDate}
                onChange={(e) => setDateRange({
                  ...dateRange,
                  endDate: e.target.value
                })}
              />
            </label>
          </div>

          {/* Charts Section */}
          <div className="charts-section">
            <div className="chart-container">
              <h2>Sentiment Trends</h2>
              <SentimentChart data={sentimentTrends} />
            </div>

            <div className="chart-container">
              <h2>Email Volume</h2>
              <VolumeChart data={volumeData} />
            </div>

            <div className="chart-container">
              <h2>Top Topics</h2>
              <TopicsCloud topics={topTopics} />
            </div>
          </div>

          {/* Footer */}
          <footer className="dashboard-footer">
            <p>
              Built with Java 17, AWS Bedrock, DynamoDB, Spring Boot, and React
            </p>
            <p>
              Architecture: Event-driven analytics pipeline with time-series aggregation
            </p>
          </footer>
        </>
      )}
    </div>
  );
}

function getDefaultStartDate() {
  const date = new Date();
  date.setDate(date.getDate() - 30);
  return date.toISOString().split('T')[0];
}

function getDefaultEndDate() {
  return new Date().toISOString().split('T')[0];
}

export default App;
