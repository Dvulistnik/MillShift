import "./build/_top.mjs";
import { zcl_production_order } from "./build/project/zcl_production_order.clas.mjs";

globalThis.calculateRemaining = async (planned, produced) => {
    const result = await zcl_production_order.calculate_remaining({
        iv_planned: planned,
        iv_produced: produced
    });
    return String(result.get());
};

globalThis.getOrders = async () => {
    const orders = await zcl_production_order.get_orders();
    const result = [];
    for (const row of orders.array()) {
        const order = row.get();
        const grade = order.basis_weight.get();
        const spec = (await zcl_production_order.get_specification({iv_basis_weight: grade})).get();
        result.push({
            orderId: order.order_id.get(),
            productName: order.product_name.get(),
            basisWeight: grade,
            planned: order.planned.get(),
            produced: order.produced.get(),
            specification: spec.basis_weight.get() === 0 ? null : {
                minWeight: spec.weight_min.get(),
                maxWeight: spec.weight_max.get(),
                minThickness: spec.thickness_min.get(),
                maxThickness: spec.thickness_max.get(),
                minMoisture: spec.moisture_min.get(),
                maxMoisture: spec.moisture_max.get()
            }
        });
    }
    return JSON.stringify(result);
};

globalThis.validateBatch = async (grade, weight, thickness, moisture) => {
    const issues = await zcl_production_order.validate_batch({
        iv_basis_weight: grade,
        iv_weight: weight,
        iv_thickness: thickness,
        iv_moisture: moisture
    });
    return JSON.stringify(issues.array().map(issue => issue.get()));
};
