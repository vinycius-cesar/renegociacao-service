INSERT INTO divida (id, cliente_id, nome_cliente, produto, valor_original, valor_atualizado, data_vencimento, dias_atraso, status) VALUES
('DIV-001', 'CLI-001', 'Joao Silva', 'CARTAO_CREDITO', 2500.00, 3200.00, '2026-01-09', 90, 'EM_ATRASO'),
('DIV-002', 'CLI-001', 'Joao Silva', 'CREDITO_PESSOAL', 5000.00, 6800.00, '2025-12-10', 120, 'NEGATIVADO'),
('DIV-003', 'CLI-002', 'Maria Santos', 'CHEQUE_ESPECIAL', 1200.00, 1450.00, '2026-02-23', 45, 'EM_ATRASO');

INSERT INTO oferta (id, cliente_id, tipo, descricao, percentual_desconto) VALUES
('OFT-001', 'CLI-001', 'DESCONTO_JUROS', '30% de desconto nos juros para pagamento a vista', 30.00),
('OFT-002', 'CLI-001', 'PARCELAMENTO_ESPECIAL', 'Parcelamento em ate 24x com taxa reduzida', 10.00);
