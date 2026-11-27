class OpenStreetMapService {
  async getCoordinates(fullAddress) {
    try {
      const response = await fetch(`https://nominatim.openstreetmap.org/search?q=${encodeURIComponent(fullAddress)}&format=json&limit=1`, {
        headers: {
          "User-Agent": "WatchStore",
          "Accept-Language": "vi-VN,vi;q=0.9"
        }
      });
      
      if (!response.ok) {
        throw new Error("Lỗi khi kết nối đến OpenStreetMap");
      }
      
      const data = await response.json();
      return data;
    } catch (error) {
      console.error("OpenStreetMap API Error:", error);
      throw error;
    }
  }
}

export default new OpenStreetMapService();
