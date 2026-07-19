import React, { useState } from 'react';
import axios from 'axios';
import { useNavigate } from 'react-router-dom'; // Yönlendirme için eklendi
import './AIAssistant.css';

const AIAssistant = ({ onCitiesFound }) => {
    const navigate = useNavigate(); // Yönlendirme kancası eklendi
    const [isOpen, setIsOpen] = useState(false);
    const [question, setQuestion] = useState('');
    const [response, setResponse] = useState(null);
    const [loading, setLoading] = useState(false);

    const handleAsk = async () => {
        if (!question.trim()) return;
        setLoading(true);
        setResponse(null);

        try {
            const res = await axios.post('http://localhost:8585/api/ai/tourism', {
                question
            });
            setResponse(res.data);
            if (onCitiesFound && res.data.cities) {
                onCitiesFound(res.data.cities.map(c => c.city));
            }
        } catch (err) {
            setResponse({ answer: 'Bir hata oluştu, lütfen tekrar deneyin.', cities: [] });
        } finally {
            setLoading(false);
        }
    };

    const handleKeyDown = (e) => {
        if (e.key === 'Enter') handleAsk();
    };

    return (
        <>
            {/* Floating buton */}
            <button
                className="ai-fab-button"
                onClick={() => setIsOpen(!isOpen)}
                title="AI Turizm Asistanı"
            >
                <span className="ai-fab-icon">✦</span>
                <span className="ai-fab-label">AI Asistan</span>
            </button>

            {/* Panel */}
            {isOpen && (
                <div className="ai-panel">
                    <div className="ai-panel-header">
                        <span>✦ Turizm Asistanı</span>
                        <button className="ai-panel-close" onClick={() => setIsOpen(false)}>×</button>
                    </div>

                    <div className="ai-panel-body">
                        <p className="ai-hint">
                            Örnek: "Nisan'da nerede denize girebilirim?" veya "Bu hafta sonu kayak yapabileceğim yer?"
                        </p>

                        <div className="ai-input-row">
                            <input
                                className="ai-input"
                                type="text"
                                placeholder="Sorunuzu yazın..."
                                value={question}
                                onChange={(e) => setQuestion(e.target.value)}
                                onKeyDown={handleKeyDown}
                            />
                            <button
                                className="ai-send-btn"
                                onClick={handleAsk}
                                disabled={loading || !question.trim()}
                            >
                                {loading ? '...' : '→'}
                            </button>
                        </div>

                        {loading && (
                            <div className="ai-loading">
                                <span>Yanıt hazırlanıyor</span>
                                <span className="ai-dots">...</span>
                            </div>
                        )}

                        {response && (
                            <div className="ai-response">
                                <p className="ai-answer">{response.answer}</p>

                                {response.cities && response.cities.length > 0 && (
                                    <div className="ai-cities">
                                        {response.cities.map((city, i) => (
                                            <div className="ai-city-card" key={i}>
                                                {/* Tıklanabilir ve yönlendirmeli şehir adı alanı */}
                                                <div
                                                    className="ai-city-name"
                                                    onClick={() => navigate(`/memories?city=${city.city}`)}
                                                    style={{ cursor: 'pointer' }}
                                                >
                                                    <span className="ai-city-pin">📍</span>
                                                    {city.city}
                                                </div>
                                                <p className="ai-city-reason">{city.reason}</p>
                                                <p className="ai-city-tip">💡 {city.tip}</p>
                                            </div>
                                        ))}
                                    </div>
                                )}
                            </div>
                        )}
                    </div>
                </div>
            )}
        </>
    );
};

export default AIAssistant;