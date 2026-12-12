CLASS zcl_production_order DEFINITION
  PUBLIC
  FINAL
  CREATE PUBLIC.

  PUBLIC SECTION.

    TYPES:
      BEGIN OF ty_order,
        order_id     TYPE string,
        product_name TYPE string,
        basis_weight TYPE i,
        planned      TYPE i,
        produced     TYPE i,
      END OF ty_order.

    TYPES ty_orders TYPE STANDARD TABLE OF ty_order
      WITH EMPTY KEY.

    TYPES ty_measurement TYPE p LENGTH 8 DECIMALS 3.

    TYPES:
      BEGIN OF ty_specification,
        basis_weight  TYPE i,
        weight_min    TYPE i,
        weight_max    TYPE i,
        thickness_min TYPE i,
        thickness_max TYPE i,
        moisture_min  TYPE ty_measurement,
        moisture_max  TYPE ty_measurement,
      END OF ty_specification.

    TYPES ty_specifications TYPE HASHED TABLE OF ty_specification
      WITH UNIQUE KEY basis_weight.

    "! Returns the quality limits for a paper grade.
    "! @parameter iv_basis_weight  | Nominal basis weight in grams per square metre
    "! @parameter rs_specification | Limits or an initial structure for an unknown grade
    CLASS-METHODS get_specification
      IMPORTING
        iv_basis_weight         TYPE i
      RETURNING
        VALUE(rs_specification) TYPE ty_specification.

    "! Returns the list of production orders.
    "! @parameter rt_orders | Production orders
    CLASS-METHODS get_orders
      RETURNING
        VALUE(rt_orders) TYPE ty_orders.

    "! Calculates the remaining production quantity.
    "! Returns zero if the production plan is exceeded.
    "!
    "! @parameter iv_planned   | Planned production quantity
    "! @parameter iv_produced  | Actual production quantity
    "! @parameter rv_remaining | Remaining production quantity
    CLASS-METHODS calculate_remaining
      IMPORTING
        iv_planned          TYPE i
        iv_produced         TYPE i
      RETURNING
        VALUE(rv_remaining) TYPE i.

ENDCLASS.

CLASS zcl_production_order IMPLEMENTATION.
  METHOD get_specification.
    DATA(lt_specifications) = VALUE ty_specifications(
      ( basis_weight  = 65
        weight_min    = 63
        weight_max    = 67
        thickness_min = 81
        thickness_max = 89
        moisture_min  = '4.5'
        moisture_max  = '7.0' )
      ( basis_weight  = 80
        weight_min    = 77
        weight_max    = 83
        thickness_min = 102
        thickness_max = 110
        moisture_min  = '4.5'
        moisture_max  = '7.0' )
      ( basis_weight  = 120
        weight_min    = 115
        weight_max    = 125
        thickness_min = 156
        thickness_max = 168
        moisture_min  = '4.5'
        moisture_max  = '7.0' ) ).

    READ TABLE lt_specifications
      WITH TABLE KEY basis_weight = iv_basis_weight
      INTO rs_specification.
    IF sy-subrc <> 0.
      CLEAR rs_specification.
    ENDIF.
  ENDMETHOD.

  METHOD get_orders.
    rt_orders = VALUE #(
      ( order_id     = '100045'
        product_name = 'Офсетная бумага'
        basis_weight = 80
        planned      = 120
        produced     = 94 )
      ( order_id     = '100046'
        product_name = 'Офсетная бумага'
        basis_weight = 65
        planned      = 85
        produced     = 85 )
      ( order_id     = '100047'
        product_name = 'Офсетная бумага'
        basis_weight = 120
        planned      = 150
        produced     = 42 ) ).
  ENDMETHOD.

  METHOD calculate_remaining.
    rv_remaining = iv_planned - iv_produced.

    IF rv_remaining < 0.
      rv_remaining = 0.
    ENDIF.
  ENDMETHOD.

ENDCLASS.
