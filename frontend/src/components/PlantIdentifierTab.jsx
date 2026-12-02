import { useState } from 'react';
import { identifyApi } from '../api/client';
import {
  FLOWER_COLORS,
  HABITATS,
  LEAF_SHAPES,
  formatRarity,
  formatTrait,
} from '../constants/traits';

export default function PlantIdentifierTab({ onUnauthorized }) {
  const [flowerColor, setFlowerColor] = useState('');
  const [leafShape, setLeafShape] = useState('');
  const [habitat, setHabitat] = useState('');
  const [minScore, setMinScore] = useState('');
  const [results, setResults] = useState([]);
  const [hasSearched, setHasSearched] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  async function handleSearch(event) {
    event.preventDefault();
    setError('');

    if (!flowerColor && !leafShape && !habitat) {
      setError(
        'Kérjük, válasszon ki legalább egy jellemzőt (virágszín, levélforma vagy élőhely).'
      );
      return;
    }

    const payload = {
      flowerColor: flowerColor || null,
      leafShape: leafShape || null,
      habitat: habitat || null,
      minScore: minScore !== '' ? Number(minScore) : null,
    };

    setLoading(true);
    try {
      const data = await identifyApi.identify(payload);
      setResults(data || []);
      setHasSearched(true);
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message || 'Hiba történt a határozás során.');
    } finally {
      setLoading(false);
    }
  }

  function handleReset() {
    setFlowerColor('');
    setLeafShape('');
    setHabitat('');
    setMinScore('');
    setResults([]);
    setHasSearched(false);
    setError('');
  }

  return (
    <section className="stack">
      <div className="card">
        <h2>Növényhatározó</h2>
        <p className="muted">
          Adja meg a megfigyelt jegyeket (virágszín 40%, levélforma 30%, élőhely 30% súlyozással).
        </p>

        <form className="form-grid" onSubmit={handleSearch}>
          <div className="field">
            <label htmlFor="id-flower-color">Virágszín</label>
            <select
              id="id-flower-color"
              value={flowerColor}
              onChange={(e) => setFlowerColor(e.target.value)}
            >
              <option value="">-- Nem megadott --</option>
              {FLOWER_COLORS.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="id-leaf-shape">Levélforma</label>
            <select
              id="id-leaf-shape"
              value={leafShape}
              onChange={(e) => setLeafShape(e.target.value)}
            >
              <option value="">-- Nem megadott --</option>
              {LEAF_SHAPES.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="id-habitat">Élőhely</label>
            <select
              id="id-habitat"
              value={habitat}
              onChange={(e) => setHabitat(e.target.value)}
            >
              <option value="">-- Nem megadott --</option>
              {HABITATS.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="id-min-score">Min. egyezés (%)</label>
            <input
              id="id-min-score"
              type="number"
              min="0"
              max="100"
              value={minScore}
              onChange={(e) => setMinScore(e.target.value)}
              placeholder="0–100 (opcionális)"
            />
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={loading}>
              {loading ? 'Keresés...' : 'Keresés'}
            </button>
            <button
              type="button"
              className="btn btn-secondary"
              onClick={handleReset}
              disabled={loading}
            >
              Alaphelyzet
            </button>
          </div>
        </form>

        {error && <div className="alert alert-danger">{error}</div>}
      </div>

      {hasSearched && (
        <div className="card">
          <div className="section-header">
            <h3>Találati lista</h3>
            <span className="muted">{results.length} faj</span>
          </div>

          {results.length === 0 ? (
            <p className="muted">Nincs a megadott szűrésnek megfelelő faj.</p>
          ) : (
            <div className="results-list">
              {results.map((item) => (
                <article
                  key={item.speciesId}
                  className={`result-card ${item.dangerWarning ? 'result-card-danger' : ''}`}
                >
                  <div className="result-top">
                    <div>
                      <h4>{item.commonName}</h4>
                      <p className="latin-name">{item.latinName}</p>
                    </div>
                    <div className="result-badges">
                      <span className="badge badge-score">{item.matchPercentage}% egyezés</span>
                      <span
                        className={`badge ${
                          item.rarityStatus === 'RARE' ? 'badge-rare' : 'badge-common'
                        }`}
                      >
                        {formatRarity(item.rarityStatus)} ({item.totalSpecimenCount} pld.)
                      </span>
                    </div>
                  </div>

                  <div className="progress-track" aria-hidden="true">
                    <div
                      className="progress-fill"
                      style={{ width: `${item.matchPercentage}%` }}
                    />
                  </div>

                  <div className="trait-row">
                    <span>
                      <strong>Virágszín:</strong> {formatTrait(item.flowerColor)}
                    </span>
                    <span>
                      <strong>Levélforma:</strong> {formatTrait(item.leafShape)}
                    </span>
                    <span>
                      <strong>Élőhely:</strong> {formatTrait(item.habitat)}
                    </span>
                    <span>
                      <strong>Toxicitás:</strong> {formatTrait(item.toxicityLevel)}
                    </span>
                  </div>

                  {item.dangerWarning && (
                    <div className="danger-banner" role="alert">
                      {item.dangerWarning}
                    </div>
                  )}
                </article>
              ))}
            </div>
          )}
        </div>
      )}
    </section>
  );
}
