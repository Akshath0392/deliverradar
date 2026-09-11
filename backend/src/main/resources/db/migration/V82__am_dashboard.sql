-- Account Management dashboard (docs/plan/deliverradar-am-dashboard-plan.md).
-- Stage-aging SLA targets keyed on lifecycle gauge_stage values. Stages without
-- a row are not SLA-tracked (mock parity: Client Hold / Unstaged untracked).
CREATE TABLE IF NOT EXISTS stage_sla_targets (
    id          BIGSERIAL PRIMARY KEY,
    stage       VARCHAR(64) NOT NULL UNIQUE,
    target_days INT         NOT NULL,
    updated_by  VARCHAR(255),
    updated_at  TIMESTAMP   NOT NULL DEFAULT NOW()
);

-- Seeds map the approved mock targets (Intake 30 · Finance 15 · Dev 45 · UAT 21 ·
-- Prod Readiness 15) onto DeliverRadar's stage vocabulary. Calibrate before demo.
INSERT INTO stage_sla_targets(stage, target_days) VALUES
    ('Received',             30),
    ('Validated',            30),
    ('Business Solutioning', 30),
    ('FSD Approval',         15),
    ('Approval',             15),
    ('In Progress',          45),
    ('UAT Released',         21),
    ('Customer Validation',  21),
    ('Ready for Production', 15)
ON CONFLICT (stage) DO NOTHING;

-- Account Management role: workspace screens only, no admin.
INSERT INTO role_screen_config(role_name, screen_ids, display_name)
SELECT 'AM', 'radar,cr,bugs,alerts,reports,clients', 'Account Management'
WHERE NOT EXISTS (SELECT 1 FROM role_screen_config WHERE role_name = 'AM');

-- All AM sections ship visible (unknown flag key = visible). Sections whose
-- data feed is not configured yet render their own empty states; flip a
-- section.radar.am.* flag to NONE in the Features Control Center to hold one back.
