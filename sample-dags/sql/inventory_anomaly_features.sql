select
    sku_id,
    warehouse_id,
    avg(on_hand_quantity) as avg_on_hand_quantity,
    stddev(on_hand_quantity) as qty_stddev,
    sum(case when stockout_flag = true then 1 else 0 end) as stockout_days
from supply.inventory_daily_snapshot
where snapshot_date >= current_date - interval '30 day'
group by 1, 2;
