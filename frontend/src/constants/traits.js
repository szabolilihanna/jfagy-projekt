export const FLOWER_COLORS = [
  { value: 'WHITE', label: 'Fehér' },
  { value: 'YELLOW', label: 'Sárga' },
  { value: 'PURPLE', label: 'Lila' },
  { value: 'RED', label: 'Piros' },
  { value: 'BLUE', label: 'Kék' },
  { value: 'NONE', label: 'Nincs / nem virágzó' },
];

export const LEAF_SHAPES = [
  { value: 'OVAL', label: 'Ovális' },
  { value: 'NEEDLE', label: 'Tűlevelű' },
  { value: 'LOBED', label: 'Karéjos' },
  { value: 'LINEAR', label: 'Szálas' },
  { value: 'HEART', label: 'Szív alakú' },
];

export const HABITATS = [
  { value: 'FOREST', label: 'Erdő' },
  { value: 'MEADOW', label: 'Rét / mezőség' },
  { value: 'WETLAND', label: 'Vizes élőhely' },
  { value: 'URBAN', label: 'Városi / parkos' },
];

export const TOXICITY_LEVELS = [
  { value: 'EDIBLE', label: 'Ehető' },
  { value: 'HARMLESS', label: 'Ártalmatlan' },
  { value: 'MILDLY_TOXIC', label: 'Enyhén mérgező' },
  { value: 'DEADLY', label: 'Halálosan mérgező' },
];

export const RARITY_LABELS = {
  RARE: 'Ritka (RARE)',
  COMMON: 'Gyakori (COMMON)',
};

const LABEL_MAP = Object.fromEntries(
  [...FLOWER_COLORS, ...LEAF_SHAPES, ...HABITATS, ...TOXICITY_LEVELS].map(
    (item) => [item.value, item.label]
  )
);

export function formatTrait(value) {
  return LABEL_MAP[value] ?? value ?? '–';
}

export function formatRarity(status) {
  return RARITY_LABELS[status] ?? status ?? '–';
}
