import { useState, useEffect, useCallback } from 'react';
import { GenderModeInfo, ModelInfo, GenderMode, TransformResponse } from './types';
import { fetchModes, fetchModels, transformText, healthCheck } from './api/transformApi';
import './App.css';

function App() {
  const [modes, setModes] = useState<GenderModeInfo[]>([]);
  const [models, setModels] = useState<ModelInfo[]>([]);
  const [selectedMode, setSelectedMode] = useState<GenderMode>('INTELLIGENT');
  const [selectedModel, setSelectedModel] = useState<string>('');
  const [inputText, setInputText] = useState<string>('');
  const [response, setResponse] = useState<TransformResponse | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isLoadingModels, setIsLoadingModels] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const [backendOnline, setBackendOnline] = useState(false);

  const loadModels = useCallback(async (preserveSelection = false) => {
    setIsLoadingModels(true);
    try {
      const modelsData = await fetchModels();
      setModels(modelsData);
      if (modelsData.length > 0 && !preserveSelection) {
        // Select first model by default
        setSelectedModel(modelsData[0].id);
      } else if (preserveSelection && selectedModel) {
        // Keep current selection if still available
        const stillExists = modelsData.some(m => m.id === selectedModel);
        if (!stillExists) {
          setSelectedModel(modelsData[0]?.id || '');
        }
      }
    } catch (e) {
      console.error('Failed to load models', e);
    } finally {
      setIsLoadingModels(false);
    }
  }, [selectedModel]);

  const handleRefreshModels = () => {
    loadModels(true);
  };

  useEffect(() => {
    const loadData = async () => {
      try {
        const [modesData, health] = await Promise.all([
          fetchModes().catch(() => []),
          healthCheck()
        ]);
        setModes(modesData);
        setBackendOnline(health);
        await loadModels();
      } catch (e) {
        console.error('Failed to load data', e);
        setBackendOnline(false);
      }
    };
    loadData();
  }, []);

  const handleTransform = async () => {
    if (!inputText.trim()) return;

    setIsLoading(true);
    setError(null);

    try {
      const result = await transformText({
        text: inputText,
        targetMode: selectedMode,
        model: selectedModel || undefined
      });
      setResponse(result);
    } catch (e) {
      setError(e instanceof Error ? e.message : 'Unbekannter Fehler');
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="app">
      <header>
        <h1>Gender Transform Test</h1>
        <span className={`status ${backendOnline ? 'online' : 'offline'}`}>
          Backend: {backendOnline ? 'Online' : 'Offline'}
        </span>
      </header>

      <main>
        <section className="controls">
          <div className="form-group">
            <label htmlFor="model">KI-Modell (Mistral AI):</label>
            <div className="model-select-row">
              <select
                id="model"
                value={selectedModel}
                onChange={e => setSelectedModel(e.target.value)}
                disabled={isLoadingModels}
              >
                {models.map(m => (
                  <option key={m.id} value={m.id}>
                    {m.name}
                  </option>
                ))}
              </select>
              <button
                onClick={handleRefreshModels}
                disabled={isLoadingModels}
                className="refresh-button"
                title="Modellliste aktualisieren"
              >
                {isLoadingModels ? '...' : '↻'}
              </button>
            </div>
          </div>

          <div className="form-group">
            <label htmlFor="mode">Gender-Modus:</label>
            <select
              id="mode"
              value={selectedMode}
              onChange={e => setSelectedMode(e.target.value as GenderMode)}
            >
              {modes.map(m => (
                <option key={m.name} value={m.name}>
                  {m.displayName} {m.recommended ? '(empfohlen)' : ''} - {m.example}
                </option>
              ))}
            </select>
          </div>
        </section>

        <section className="input-section">
          <label htmlFor="input">Eingabetext:</label>
          <textarea
            id="input"
            value={inputText}
            onChange={e => setInputText(e.target.value)}
            placeholder="Geben Sie hier den zu transformierenden Text ein..."
            rows={6}
          />
        </section>

        <button
          onClick={handleTransform}
          disabled={isLoading || !inputText.trim() || !backendOnline}
          className="transform-button"
        >
          {isLoading ? 'Transformiere...' : 'Transformieren'}
        </button>

        {error && <div className="error">{error}</div>}

        {response && (
          <section className="output-section">
            <h2>Ergebnis:</h2>
            <div className="output-text">{response.transformedText}</div>

            <div className="metadata">
              <span>Verarbeitungszeit: {response.processingTimeMs}ms</span>
              <span>Aus Cache: {response.fromCache ? 'Ja' : 'Nein'}</span>
              <span>Modus: {response.appliedMode}</span>
            </div>

            {response.nudge && (
              <div className="nudge">
                <p>{response.nudge.message}</p>
                <a href={response.nudge.learnMoreUrl} target="_blank" rel="noopener noreferrer">
                  Mehr erfahren
                </a>
              </div>
            )}
          </section>
        )}
      </main>
    </div>
  );
}

export default App;
