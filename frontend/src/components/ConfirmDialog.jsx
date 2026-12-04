export default function ConfirmDialog({ open, titulo, mensagem, onConfirm, onCancel, confirmLabel = 'Confirmar' }) {
  if (!open) return null
  return (
    <div className="modal-backdrop" onClick={onCancel}>
      <div className="modal" onClick={(e) => e.stopPropagation()}>
        <h3>{titulo}</h3>
        <p>{mensagem}</p>
        <div className="modal-actions">
          <button className="secondary" onClick={onCancel}>Cancelar</button>
          <button className="danger" onClick={onConfirm}>{confirmLabel}</button>
        </div>
      </div>
    </div>
  )
}
