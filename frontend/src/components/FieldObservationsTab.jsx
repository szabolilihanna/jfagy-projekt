import { useCallback, useEffect, useState } from 'react';
import { observationsApi } from '../api/client';
import { formatTrait } from '../constants/traits';

function getTodayIso() {
  return new Date().toISOString().slice(0, 10);
}

function createEmptyForm(defaultSpeciesId = '') {
  return {
    plantSpeciesId: defaultSpeciesId,
    locationName: '',
    observedDate: getTodayIso(),
    specimenCount: '1',
    notes: '',
  };
}

export default function FieldObservationsTab({
  plants,
  onObservationsChanged,
  onUnauthorized,
}) {
  const [observations, setObservations] = useState([]);
  const [filterSpeciesId, setFilterSpeciesId] = useState('');
  const [form, setForm] = useState(() =>
    createEmptyForm(plants[0]?.id ? String(plants[0].id) : '')
  );
  const [editingId, setEditingId] = useState(null);
  const [loading, setLoading] = useState(false);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  const loadObservations = useCallback(
    async (speciesFilter) => {
      setLoading(true);
      setError('');
      try {
        const data = await observationsApi.list(speciesFilter || null);
        setObservations(data || []);
      } catch (err) {
        if (err.status === 401) {
          onUnauthorized();
          return;
        }
        setError(err.message || 'Nem sikerült betölteni az észleléseket.');
      } finally {
        setLoading(false);
      }
    },
    [onUnauthorized]
  );

  useEffect(() => {
    loadObservations(filterSpeciesId);
  }, [filterSpeciesId, loadObservations]);

  useEffect(() => {
    if (!form.plantSpeciesId && plants.length > 0) {
      setForm((prev) => ({ ...prev, plantSpeciesId: String(plants[0].id) }));
    }
  }, [plants, form.plantSpeciesId]);

  function handleChange(field, value) {
    setForm((prev) => ({ ...prev, [field]: value }));
  }

  function startEdit(obs) {
    setEditingId(obs.id);
    setForm({
      plantSpeciesId: String(obs.plantSpeciesId),
      locationName: obs.locationName,
      observedDate: obs.observedDate,
      specimenCount: String(obs.specimenCount),
      notes: obs.notes ?? '',
    });
    setError('');
    setSuccess('');
  }

  function cancelEdit() {
    setEditingId(null);
    setForm(createEmptyForm(plants[0]?.id ? String(plants[0].id) : ''));
    setError('');
  }

  async function handleSubmit(event) {
    event.preventDefault();
    setError('');
    setSuccess('');

    if (!form.plantSpeciesId) {
      setError('Válasszon ki egy növényfajt az észleléshez.');
      return;
    }

    const payload = {
      plantSpeciesId: Number(form.plantSpeciesId),
      locationName: form.locationName.trim(),
      observedDate: form.observedDate,
      specimenCount: Number(form.specimenCount),
      notes: form.notes.trim() || null,
    };

    setSaving(true);
    try {
      if (editingId !== null) {
        await observationsApi.update(editingId, payload);
        setSuccess('A terepi észlelés sikeresen frissítve.');
      } else {
        await observationsApi.create(payload);
        setSuccess('Az új terepi észlelés sikeresen rögzítve.');
      }
      setEditingId(null);
      setForm(createEmptyForm(plants[0]?.id ? String(plants[0].id) : ''));
      await loadObservations(filterSpeciesId);
      await onObservationsChanged();
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message || 'Nem sikerült menteni az észlelést.');
    } finally {
      setSaving(false);
    }
  }

  async function handleDelete(obs) {
    setError('');
    setSuccess('');
    const confirmed = window.confirm(
      `Biztosan törli a(z) "${obs.plantCommonName}" (${obs.locationName}) észlelését?`
    );
    if (!confirmed) {
      return;
    }

    try {
      await observationsApi.remove(obs.id);
      if (editingId === obs.id) {
        cancelEdit();
      }
      setSuccess('A terepi észlelés törölve.');
      await loadObservations(filterSpeciesId);
      await onObservationsChanged();
    } catch (err) {
      if (err.status === 401) {
        onUnauthorized();
        return;
      }
      setError(err.message || 'Nem sikerült törölni az észlelést.');
    }
  }

  return (
    <section className="stack">
      <div className="card">
        <h2>
          {editingId !== null
            ? 'Terepi észlelés szerkesztése'
            : 'Új terepi észlelés rögzítése'}
        </h2>

        <form className="form-grid" onSubmit={handleSubmit}>
          <div className="field">
            <label htmlFor="obs-species">Növényfaj</label>
            <select
              id="obs-species"
              value={form.plantSpeciesId}
              onChange={(e) => handleChange('plantSpeciesId', e.target.value)}
              required
            >
              <option value="">-- Válasszon növényfajt --</option>
              {plants.map((plant) => (
                <option key={plant.id} value={plant.id}>
                  {plant.commonName} ({plant.latinName})
                </option>
              ))}
            </select>
          </div>

          <div className="field">
            <label htmlFor="obs-location">Helyszín</label>
            <input
              id="obs-location"
              type="text"
              maxLength={150}
              value={form.locationName}
              onChange={(e) => handleChange('locationName', e.target.value)}
              placeholder="pl. Bükk - Szilvásvárad"
              required
            />
          </div>

          <div className="field">
            <label htmlFor="obs-date">Észlelés dátuma</label>
            <input
              id="obs-date"
              type="date"
              value={form.observedDate}
              onChange={(e) => handleChange('observedDate', e.target.value)}
              required
            />
          </div>

          <div className="field">
            <label htmlFor="obs-count">Példányszám</label>
            <input
              id="obs-count"
              type="number"
              min="1"
              value={form.specimenCount}
              onChange={(e) => handleChange('specimenCount', e.target.value)}
              required
            />
          </div>

          <div className="field field-wide">
            <label htmlFor="obs-notes">Megjegyzés (opcionális)</label>
            <textarea
              id="obs-notes"
              rows={2}
              maxLength={1000}
              value={form.notes}
              onChange={(e) => handleChange('notes', e.target.value)}
              placeholder="Élőhelyi megjegyzés, virágzási állapot..."
            />
          </div>

          <div className="form-actions">
            <button
              type="submit"
              className="btn btn-primary"
              disabled={saving || plants.length === 0}
            >
              {saving
                ? 'Mentés...'
                : editingId !== null
                  ? 'Módosítás mentése'
                  : 'Észlelés rögzítése'}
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
          <h3>Terepi észlelések</h3>
          <div className="filter-inline">
            <label htmlFor="obs-filter">Szűrés fajra:</label>
            <select
              id="obs-filter"
              value={filterSpeciesId}
              onChange={(e) => setFilterSpeciesId(e.target.value)}
            >
              <option value="">Összes növényfaj</option>
              {plants.map((plant) => (
                <option key={plant.id} value={plant.id}>
                  {plant.commonName}
                </option>
              ))}
            </select>
          </div>
        </div>

        {loading ? (
          <p className="muted">Betöltés...</p>
        ) : observations.length === 0 ? (
          <p className="muted">Nincs megjeleníthető terepi észlelés.</p>
        ) : (
          <div className="table-wrap">
            <table>
              <thead>
                <tr>
                  <th>Növényfaj</th>
                  <th>Mérgezőség</th>
                  <th>Helyszín</th>
                  <th>Dátum</th>
                  <th>Példányszám</th>
                  <th>Megjegyzés</th>
                  <th>Műveletek</th>
                </tr>
              </thead>
              <tbody>
                {observations.map((obs) => (
                  <tr key={obs.id}>
                    <td>
                      <strong>{obs.plantCommonName}</strong>
                      <div className="latin-sub">{obs.plantLatinName}</div>
                    </td>
                    <td>
                      <span
                        className={`badge badge-toxicity-${obs.toxicityLevel.toLowerCase()}`}
                      >
                        {formatTrait(obs.toxicityLevel)}
                      </span>
                    </td>
                    <td>{obs.locationName}</td>
                    <td>{obs.observedDate}</td>
                    <td>{obs.specimenCount}</td>
                    <td className="notes-cell">{obs.notes || '–'}</td>
                    <td className="actions-cell">
                      <button
                        type="button"
                        className="btn btn-sm btn-secondary"
                        onClick={() => startEdit(obs)}
                      >
                        Szerkesztés
                      </button>
                      <button
                        type="button"
                        className="btn btn-sm btn-danger"
                        onClick={() => handleDelete(obs)}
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
