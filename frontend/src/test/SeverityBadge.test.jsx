import React from 'react';
import { render, screen } from '@testing-library/react';
import { describe, it, expect } from 'vitest';
import SeverityBadge from '../components/SeverityBadge';

describe('SeverityBadge', () => {
  it('renders CRITICAL severity badge', () => {
    render(<SeverityBadge severity="CRITICAL" />);
    expect(screen.getByText('CRITICAL')).toBeInTheDocument();
  });

  it('defaults to LOW when severity is missing', () => {
    render(<SeverityBadge />);
    expect(screen.getByText('LOW')).toBeInTheDocument();
  });
});
