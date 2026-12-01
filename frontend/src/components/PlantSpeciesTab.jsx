import { useState } from 'react';
import { plantsApi } from '../api/client';
import {
  FLOWER_COLORS,
  HABITATS,
  LEAF_SHAPES,
  TOXICITY_LEVELS,
  formatTrait,
} from '../constants/traits';

const EMPTY_FORM = {
  commonName: '',
  latinName: '',
  flowerColor: 'WHITE',
  leafShape: 'OVAL',
  habitat: 'MEADOW',
  toxicityLevel: 'HARMLESS',
};

export default function PlantSpeciesTab({
  plants,
  loading,
  onRefresh,
  onUnauthorized,
}) {
  const [form, setForm] = useState(EMPTY_FORM);
  const [editingId, setEditingId] = useState(null);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  function handleChange(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }));
  }

  function startEdit(plant) {
    setEditingId(plant.id);
    setForm({
      commonName: plant.commonName,
      latinName: plant.latinName,
      flowerColor: plant.flowerColor,
      leafShape: plant.leafShape,
      habitat: plant.habitat,
      toxicityLevel: plant.toxicityLevel,
    });
    setError('');
    setSuccess('');
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(EMPTY_FORM);
    setError('');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setSuccess('');
    setSaving(true);

    const payload = {
      commonName: form.commonName.trim(),
      latinName: form.latinName.trim(),
      flowerColor: form.flowerColor,
      leafShape: form.leafShape,
      habitat: form.habitat,
      toxicityLevel: form.toxicityLevel,
    };

    try {
      if (editingId !== null) {
        await plantsApi.update(editingId, payload);
        setSuccess('A növényfaj adatai sikeresen frissültek.');
      } else {
        await plantsApi.create(payload);
        setSuccess('Az új növényfaj sikeresen létrehozva.');
      }
      setEditingId(null);
      setForm(EMPTY_FORM);
      await onRefresh();
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message || 'Nem sikerült menteni a növényfajt.');
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(plant) {
    setError('');
    setSuccess('');
    const confirmed = window.confirm(
      `Biztosan törli a(z) "${plant.commonName}" növényfajt?`
    );
    if (!confirmed) {
      return;
    }

    try {
      await plantsApi.remove(plant.id);
      if (editingId === plant.id) {
        cancelEdit();
      }
      setSuccess(`A(z) "${plant.commonName}" faj törölve.`);
      await onRefresh();
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message || 'Nem sikerült törölni a növényfajt.');
    }
  }

  return (
    <section className="stack">
      <div className="card">
        <h2>{editingId !== null ? 'Növényfaj szerkesztése' : 'Új növényfaj felvétele'}</h2>

        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="plant-common-name">Magyar név</label>
            <input
              id="plant-common-name"
              type="text"
              maxLength={120}
              value={form.commonName}
              onChange={(e) => handleChange('commonName', e.target.value)}
              placeholder="pl. Medvehagyma"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="plant-latin-name">Latin név</label>
            <input
              id="plant-latin-name"
              type="text"
              maxLength={150}
              value={form.latinName}
              onChange={(e) => handleChange('latinName', e.target.value)}
              placeholder="pl. Allium ursinum"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="plant-flower-color">Virágszín</label>
            <select
              id="plant-flower-color"
              value={form.flowerColor}
              onChange={(e) => handleChange('flowerColor', e.target.value)}
            >
              {FLOWER_COLORS.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="plant-leaf-shape">Levélforma</label>
            <select
              id="plant-leaf-shape"
              value={form.leafShape}
              onChange={(e) => handleChange('leafShape', e.target.value)}
            >
              {LEAF_SHAPES.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="plant-habitat">Élőhely</label>
            <select
              id="plant-habitat"
              value={form.habitat}
              onChange={(e) => handleChange('habitat', e.target.value)}
            >
              {HABITATS.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="plant-toxicity">Mérgezőség</label>
            <select
              id="plant-toxicity"
              value={form.toxicityLevel}
              onChange={(e) => handleChange('toxicityLevel', e.target.value)}
            >
              {TOXICITY_LEVELS.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          <div className="form-actions">
            <button type="submit" className="btn btn-primary" disabled={saving}>
              {saving
                ? 'Mentés...'
                : editingId !== null
                  ? 'Módosítás mentése'
                  : 'Faj hozzáadása'}
            </button>
            {editingId !== null && (
              <button
                type="button"
                className="btn btn-secondary"
                onClick={cancelEdit}
                disabled={saving}
              >
                Mégse
              </button>
            )}
          </div>
        </form>

        {error && <div className="alert alert-danger">{error}</div>}
        {success && <div className="alert alert-success">{success}</div>}
      </div>

      <div className="card">
        <div className="section-header">
          <h3>Növényfajok listája</h3>
          <span className="muted">{plants.length} faj</span>
        </div>

        {loading ? (
          <p className="muted">Betöltés...</p>
        ) : plants.length === 0 ? (
          <p className="muted">Még nincs rögzített növényfaj.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Magyar név</th>
                  <th>Latin név</th>
                  <th>Virágszín</th>
                  <th>Levélforma</th>
                  <th>Élőhely</th>
                  <th>Mérgezőség</th>
                  <th>Észlelések</th>
                  <th>Műveletek</th>
                </tr>
              </thead>
              <tbody>
                {plants.map((plant) => (
                  <tr key={plant.id}>
                    <td>
                      <strong>{plant.commonName}</strong>
                    </td>
                    <td className="latin-cell">{plant.latinName}</td>
                    <td>{formatTrait(plant.flowerColor)}</td>
                    <td>{formatTrait(plant.leafShape)}</td>
                    <td>{formatTrait(plant.habitat)}</td>
                    <td>
                      <span
                        className={`badge badge-toxicity-${plant.toxicityLevel.toLowerCase()}`}
                      >
                        {formatTrait(plant.toxicityLevel)}
                      </span>
                    </td>
                    <td>{plant.observationCount}</td>
                    <td className="actions-cell">
                      <button
                        type="button"
                        className="btn btn-sm btn-secondary"
                        onClick={() => startEdit(plant)}
                      >
                        Szerkesztés
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() => handleDelete(plant)}
                      >
                        Törlés
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </section>
  );
}
