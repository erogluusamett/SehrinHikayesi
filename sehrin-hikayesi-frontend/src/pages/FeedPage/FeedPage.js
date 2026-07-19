import React, { useEffect, useState } from 'react';
import { useLocation } from 'react-router-dom';
import PostCard from '../../components/PostCard';
import './FeedPage.css';
import axios from 'axios';

const cityMap = {
    "Adana": 1, "Adıyaman": 2, "Afyonkarahisar": 3, "Ağrı": 4, "Amasya": 5, "Ankara": 6,
    "Antalya": 7, "Artvin": 8, "Aydın": 9, "Balıkesir": 10, "Bilecik": 11, "Bingöl": 12,
    "Bitlis": 13, "Bolu": 14, "Burdur": 15, "Bursa": 16, "Çanakkale": 17, "Çankırı": 18,
    "Çorum": 19, "Denizli": 20, "Diyarbakır": 21, "Edirne": 22, "Elazığ": 23, "Erzincan": 24,
    "Erzurum": 25, "Eskişehir": 26, "Gaziantep": 27, "Giresun": 28, "Gümüşhane": 29, "Hakkâri": 30,
    "Hatay": 31, "Isparta": 32, "Mersin": 33, "İstanbul": 34, "İzmir": 35, "Kars": 36,
    "Kastamonu": 37, "Kayseri": 38, "Kırklareli": 39, "Kırşehir": 40, "Kocaeli": 41,
    "Konya": 42, "Kütahya": 43, "Malatya": 44, "Manisa": 45, "Kahramanmaraş": 46,
    "Mardin": 47, "Muğla": 48, "Muş": 49, "Nevşehir": 50, "Niğde": 51, "Ordu": 52,
    "Rize": 53, "Sakarya": 54, "Samsun": 55, "Siirt": 56, "Sinop": 57, "Sivas": 58,
    "Tekirdağ": 59, "Tokat": 60, "Trabzon": 61, "Tunceli": 62, "Şanlıurfa": 63, "Uşak": 64,
    "Van": 65, "Yozgat": 66, "Zonguldak": 67, "Aksaray": 68, "Bayburt": 69, "Karaman": 70,
    "Kırıkkale": 71, "Batman": 72, "Şırnak": 73, "Bartın": 74, "Ardahan": 75, "Iğdır": 76,
    "Yalova": 77, "Karabük": 78, "Kilis": 79, "Osmaniye": 80, "Düzce": 81
};

// OpenWeather Türkçe şehir adı → İngilizce eşleştirme (API için)
const cityNameEN = {
    "Adana": "Adana", "Adıyaman": "Adiyaman", "Afyonkarahisar": "Afyonkarahisar",
    "Ağrı": "Agri", "Amasya": "Amasya", "Ankara": "Ankara", "Antalya": "Antalya",
    "Artvin": "Artvin", "Aydın": "Aydin", "Balıkesir": "Balikesir", "Bilecik": "Bilecik",
    "Bingöl": "Bingol", "Bitlis": "Bitlis", "Bolu": "Bolu", "Burdur": "Burdur",
    "Bursa": "Bursa", "Çanakkale": "Canakkale", "Çankırı": "Cankiri", "Çorum": "Corum",
    "Denizli": "Denizli", "Diyarbakır": "Diyarbakir", "Edirne": "Edirne", "Elazığ": "Elazig",
    "Erzincan": "Erzincan", "Erzurum": "Erzurum", "Eskişehir": "Eskisehir",
    "Gaziantep": "Gaziantep", "Giresun": "Giresun", "Gümüşhane": "Gumushane",
    "Hakkâri": "Hakkari", "Hatay": "Hatay", "Isparta": "Isparta", "Mersin": "Mersin",
    "İstanbul": "Istanbul", "İzmir": "Izmir", "Kars": "Kars", "Kastamonu": "Kastamonu",
    "Kayseri": "Kayseri", "Kırklareli": "Kirklareli", "Kırşehir": "Kirsehir",
    "Kocaeli": "Kocaeli", "Konya": "Konya", "Kütahya": "Kutahya", "Malatya": "Malatya",
    "Manisa": "Manisa", "Kahramanmaraş": "Kahramanmaras", "Mardin": "Mardin",
    "Muğla": "Mugla", "Muş": "Mus", "Nevşehir": "Nevsehir", "Niğde": "Nigde",
    "Ordu": "Ordu", "Rize": "Rize", "Sakarya": "Sakarya", "Samsun": "Samsun",
    "Siirt": "Siirt", "Sinop": "Sinop", "Sivas": "Sivas", "Tekirdağ": "Tekirdag",
    "Tokat": "Tokat", "Trabzon": "Trabzon", "Tunceli": "Tunceli", "Şanlıurfa": "Sanliurfa",
    "Uşak": "Usak", "Van": "Van", "Yozgat": "Yozgat", "Zonguldak": "Zonguldak",
    "Aksaray": "Aksaray", "Bayburt": "Bayburt", "Karaman": "Karaman", "Kırıkkale": "Kirikkale",
    "Batman": "Batman", "Şırnak": "Sirnak", "Bartın": "Bartin", "Ardahan": "Ardahan",
    "Iğdır": "Igdir", "Yalova": "Yalova", "Karabük": "Karabuk", "Kilis": "Kilis",
    "Osmaniye": "Osmaniye", "Düzce": "Duzce"
};

const weatherIcons = {
    "Clear": "☀️", "Clouds": "☁️", "Rain": "🌧️", "Drizzle": "🌦️",
    "Thunderstorm": "⛈️", "Snow": "❄️", "Mist": "🌫️", "Fog": "🌫️",
    "Haze": "🌫️", "Dust": "💨", "Sand": "💨", "Ash": "🌋",
    "Squall": "💨", "Tornado": "🌪️"
};

const FeedPage = () => {
    const location = useLocation();
    const queryParams = new URLSearchParams(location.search);
    const rawCity = queryParams.get('city');

    const [posts, setPosts] = useState([]);
    const [loading, setLoading] = useState(true);
    const [validCity, setValidCity] = useState('');
    const [invalidCity, setInvalidCity] = useState(false);
    const [weather, setWeather] = useState(null);

    useEffect(() => {
        const fetchCityPosts = async () => {
            if (!rawCity) { setInvalidCity(true); setLoading(false); return; }

            const formattedCity = rawCity.charAt(0).toUpperCase() + rawCity.slice(1).toLowerCase();
            const cityId = cityMap[formattedCity];

            if (!cityId) { setInvalidCity(true); setLoading(false); return; }

            setValidCity(formattedCity);

            try {
                const token = localStorage.getItem("token");
                const res = await axios.get(`http://localhost:8585/api/stories/by-city/${cityId}`, {
                    headers: { Authorization: `Bearer ${token}` }
                });
                setPosts(res.data.reverse());
            } catch (err) {
                console.error("Anılar alınırken hata:", err);
            } finally {
                setLoading(false);
            }
        };

        const fetchWeather = async () => {
            if (!rawCity) return;
            const formattedCity = rawCity.charAt(0).toUpperCase() + rawCity.slice(1).toLowerCase();
            const cityEN = cityNameEN[formattedCity];
            if (!cityEN) return;

            try {
                const apiKey = process.env.REACT_APP_OPENWEATHER_KEY;
                const res = await axios.get(
                    `https://api.openweathermap.org/data/2.5/weather?q=${cityEN},TR&appid=${apiKey}&units=metric&lang=tr`
                );
                setWeather(res.data);
            } catch (err) {
                console.error("Hava durumu alınamadı:", err);
            }
        };

        fetchCityPosts();
        fetchWeather();
    }, [rawCity]);

    return (
        <div className="feed-container">
            {invalidCity ? (
                <h2 className="city-title">❗ Geçersiz şehir adı.</h2>
            ) : (
                <>
                    <h2 className="city-title">{validCity} Anıları</h2>

                    {/* Hava durumu widget */}
                    {weather && (
                        <div className="weather-widget">
                            <div className="weather-icon">
                                {weatherIcons[weather.weather[0].main] || "🌤️"}
                            </div>
                            <div className="weather-info">
                                <span className="weather-temp">
                                    {Math.round(weather.main.temp)}°C
                                </span>
                                <span className="weather-desc">
                                    {weather.weather[0].description}
                                </span>
                            </div>
                            <div className="weather-details">
                                <span>💧 {weather.main.humidity}%</span>
                                <span>💨 {Math.round(weather.wind.speed * 3.6)} km/s</span>
                                <span>🌡️ Hissedilen {Math.round(weather.main.feels_like)}°C</span>
                            </div>
                        </div>
                    )}

                    <div className="post-list">
                        {loading ? (
                            <p>Yükleniyor...</p>
                        ) : posts.length > 0 ? (
                            posts.map(post => <PostCard key={post.id} post={post} />)
                        ) : (
                            <p className="no-post">Bu şehir için anı bulunamadı.</p>
                        )}
                    </div>
                </>
            )}
        </div>
    );
};

export default FeedPage;