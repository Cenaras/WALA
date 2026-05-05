/*
 * Copyright (c) 2002,2006 IBM Corporation.
 * All rights reserved. This program and the accompanying materials
 * are made available under the terms of the Eclipse Public License v1.0
 * which accompanies this distribution, and is available at
 * http://www.eclipse.org/legal/epl-v10.html
 *
 * Contributors:
 *     IBM Corporation - initial API and implementation
 */
package com.ibm.wala.shrike.shrikeBT;

import javax.annotation.Nullable;

/** This class represents put and putstatic instructions. */
public class PutInstruction extends Instruction implements IPutInstruction {
  @Nullable protected String type;

  @Nullable protected String classType;

  @Nullable protected String fieldName;

  PutInstruction(
      short opcode, @Nullable String type, @Nullable String classType, @Nullable String fieldName) {
    super(opcode);
    this.type = type;
    this.classType = classType;
    this.fieldName = fieldName;
  }

  @Nullable
  ConstantPoolReader getLazyConstantPool() {
    return null;
  }

  static final class Lazy extends PutInstruction {
    private final ConstantPoolReader cp;

    private final int index;

    Lazy(short opcode, ConstantPoolReader cp, int index) {
      super(opcode, null, null, null);
      this.index = index;
      this.cp = cp;
    }

    @Override
    ConstantPoolReader getLazyConstantPool() {
      return cp;
    }

    int getCPIndex() {
      return index;
    }

    @Override
    public String getClassType() {
      if (classType == null) {
        classType = cp.getConstantPoolMemberClassType(index);
      }
      return classType;
    }

    @Override
    public String getFieldName() {
      if (fieldName == null) {
        fieldName = cp.getConstantPoolMemberName(index);
      }
      return fieldName;
    }

    @Override
    public String getFieldType() {
      if (type == null) {
        type = cp.getConstantPoolMemberType(index);
      }
      return type;
    }
  }

  static PutInstruction make(ConstantPoolReader cp, int index, boolean isStatic) {
    return new Lazy(isStatic ? OP_putstatic : OP_putfield, cp, index);
  }

  public static PutInstruction make(
      String type, String className, String fieldName, boolean isStatic) {
    if (type == null) {
      throw new IllegalArgumentException("type must not be null");
    }
    if (className == null) {
      throw new IllegalArgumentException("className must not be null");
    }
    if (fieldName == null) {
      throw new IllegalArgumentException("fieldName must not be null");
    }
    return new PutInstruction(isStatic ? OP_putstatic : OP_putfield, type, className, fieldName);
  }

  @Override
  public final boolean equals(Object o) {
    if (o instanceof PutInstruction) {
      PutInstruction i = (PutInstruction) o;
      return java.util.Objects.equals(getFieldType(), i.getFieldType())
          && java.util.Objects.equals(getClassType(), i.getClassType())
          && java.util.Objects.equals(getFieldName(), i.getFieldName())
          && i.opcode == opcode;
    } else {
      return false;
    }
  }

  @Nullable
  @Override
  public String getClassType() {
    return classType;
  }

  @Nullable
  @Override
  public String getFieldType() {
    return type;
  }

  @Nullable
  @Override
  public String getFieldName() {
    return fieldName;
  }

  @Override
  public final boolean isStatic() {
    return opcode == OP_putstatic;
  }

  @Override
  public final int hashCode() {
    return (getClassType() == null ? 1 : getClassType().hashCode())
        + 9011 * (getClassType() == null ? 1 : getClassType().hashCode())
        + 317 * (getFieldName() == null ? 1 : getFieldName().hashCode())
        + opcode;
  }

  @Override
  public final int getPoppedCount() {
    return isStatic() ? 1 : 2;
  }

  @Override
  public final String toString() {
    return "Put("
        + getFieldType()
        + ','
        + (isStatic() ? "STATIC" : "NONSTATIC")
        + ','
        + getClassType()
        + ','
        + getFieldName()
        + ')';
  }

  @Override
  public final void visit(IInstruction.Visitor v) throws NullPointerException {
    v.visitPut(this);
  }

  @Override
  public boolean isPEI() {
    return !isStatic();
  }
}
