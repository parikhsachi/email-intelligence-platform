import axios from 'axios';

const API_BASE_URL = process.env.REACT_APP_API_URL || 'http://localhost:8080/api';

/**
 * Client for Email Intelligence Analytics API
 */
export const analyticsClient = {
  /**
   * Get dashboard summary
   */
  async getDashboardSummary() {
    const response = await axios.get(`${API_BASE_URL}/dashboard/summary`);
    return response.data;
  },

  /**
   * Get sentiment trends for date range
   */
  async getSentimentTrends(startDate, endDate) {
    const response = await axios.get(`${API_BASE_URL}/sentiment/trends`, {
      params: { startDate, endDate }
    });
    return response.data;
  },

  /**
   * Get sentiment statistics
   */
  async getSentimentStats(startDate, endDate) {
    const response = await axios.get(`${API_BASE_URL}/sentiment/stats`, {
      params: { startDate, endDate }
    });
    return response.data;
  },

  /**
   * Get top topics
   */
  async getTopTopics(limit = 10) {
    const response = await axios.get(`${API_BASE_URL}/topics/top`, {
      params: { limit }
    });
    return response.data;
  },

  /**
   * Get daily email volume
   */
  async getDailyVolume(startDate, endDate) {
    const response = await axios.get(`${API_BASE_URL}/volume/daily`, {
      params: { startDate, endDate }
    });
    return response.data;
  },

  /**
   * Get predictions
   */
  async getPredictions() {
    const response = await axios.get(`${API_BASE_URL}/insights/predictions`);
    return response.data;
  }
};
